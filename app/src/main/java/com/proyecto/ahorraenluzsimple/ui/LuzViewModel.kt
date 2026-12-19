package com.proyecto.ahorraenluzsimple.ui


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyecto.ahorraenluzsimple.data.RetrofitClient
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

class LuzViewModel : ViewModel() {

    // Estado observable por Jetpack Compose. Empieza en "Cargando"
    var uiState: LuzUiState by mutableStateOf(LuzUiState.Cargando)
        private set // Solo el ViewModel puede modificarlo; la pantalla solo puede leerlo

    // El bloque init se ejecuta automáticamente al crearse el ViewModel (como @PostConstruct en Spring)
    init {
        cargarPreciosDeHoy()
    }

    fun cargarPreciosDeHoy() {
        // viewModelScope es un entorno de corrutina que se cancela solo si el ViewModel se destruye
        viewModelScope.launch {
            uiState = LuzUiState.Cargando
            try {
                // 1. Calculamos la fecha actual dinámicamente (formato YYYY-MM-DD)
                val hoy = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val inicioDia = "${hoy}T00:00"
                val finDia = "${hoy}T23:59"

                // 2. Llamamos a la API de Red Eléctrica
                val respuesta = RetrofitClient.apiService.obtenerPreciosLuz(
                    fechaInicio = inicioDia,
                    fechaFin = finDia
                )

                // 3. Extraemos la lista de valores del indicador PVPC ("1001")
                val valoresCrudos = respuesta.included.find { it.id == "1001" }?.attributes?.values ?: emptyList()

                if (valoresCrudos.isEmpty()) {
                    uiState = LuzUiState.Error("No se encontraron datos del PVPC para hoy.")
                    return@launch
                }

                // 4. Calculamos la media del día para saber qué horas son baratas
                val media = valoresCrudos.map { it.precioMwh / 1000.0 }.average()

                // 5. Transformamos los DTOs crudos en nuestros modelos limpios de UI
                val listaProcesada = valoresCrudos.map { dto ->
                    // Parseamos el datetime ISO ("2026-12-16T14:00:00.000+01:00") para sacar la hora
                    val fechaHoraParseada = OffsetDateTime.parse(dto.fechaHora)
                    val horaInt = fechaHoraParseada.hour
                    val horaFormateada = String.format("%02d:00", horaInt)
                    val precioEnKwh = dto.precioMwh / 1000.0

                    HoraPrecioUi(
                        horaTexto = horaFormateada,
                        horaNumerica = horaInt,
                        precioKwh = precioEnKwh,
                        esBarata = precioEnKwh <= media
                    )
                }

                // 6. Buscamos los datos destacados (hora actual, mínima y máxima)
                val horaDelReloj = LocalTime.now().hour
                val actual = listaProcesada.find { it.horaNumerica == horaDelReloj }
                val masBarata = listaProcesada.minByOrNull { it.precioKwh }
                val masCara = listaProcesada.maxByOrNull { it.precioKwh }

                // 7. Actualizamos el estado a Éxito. ¡La pantalla se enterará al instante!
                uiState = LuzUiState.Exito(
                    listaHoras = listaProcesada,
                    horaActual = actual,
                    horaMasBarata = masBarata,
                    horaMasCara = masCara,
                    precioMedio = media
                )

            } catch (e: Exception) {
                uiState = LuzUiState.Error("Error de conexión: ${e.localizedMessage ?: "Desconocido"}")
            }
        }
    }
}