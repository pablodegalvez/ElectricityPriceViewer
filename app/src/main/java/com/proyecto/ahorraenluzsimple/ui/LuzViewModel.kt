package com.proyecto.ahorraenluzsimple.ui


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proyecto.ahorraenluzsimple.data.RetrofitClient
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

class LuzViewModel : ViewModel() {

    // Estado observable por Jetpack Compose. Empieza en "Cargando"
    var uiState: LuzUiState by mutableStateOf(LuzUiState.Cargando)
        private set // Solo el ViewModel puede modificarlo; la pantalla solo puede leerlo

    // Guardamos qué pestaña está activa por si el usuario pulsa "Reintentar"
    var viendoHoy: Boolean by mutableStateOf(true)
        private set

    // El bloque init se ejecuta automáticamente al crearse el ViewModel (como @PostConstruct en Spring)
    init {
        cargarPrecios(esHoy = true)
    }

    fun cargarPrecios(esHoy: Boolean = viendoHoy) {
        viendoHoy = esHoy
        // viewModelScope es un entorno de corrutina que se cancela solo si el ViewModel se destruye
        viewModelScope.launch {
            uiState = LuzUiState.Cargando
            try {
                // Si esHoy es true usamos hoy; si no, sumamos 1 día con plusDays(1)
                val fechaObjetivo = if (esHoy) LocalDate.now() else LocalDate.now().plusDays(1)
                val fechaFormateada = fechaObjetivo.format(DateTimeFormatter.ISO_LOCAL_DATE)

                val inicioDia = "${fechaFormateada}T00:00"
                val finDia = "${fechaFormateada}T23:59"

                // 2. Llamamos a la API de Red Eléctrica
                val respuesta = RetrofitClient.apiService.obtenerPreciosLuz(
                    fechaInicio = inicioDia,
                    fechaFin = finDia
                )

                // 3. Extraemos la lista de valores del indicador PVPC ("1001")
                val valoresCrudos = respuesta.included.find { it.id == "1001" }?.attributes?.values ?: emptyList()

                if (valoresCrudos.isEmpty()) {
                    val msg = if (esHoy) {
                        "No se encontraron datos del PVPC para hoy."
                    } else {
                        "Los precios de mañana aún no están disponibles. Red Eléctrica suele publicarlos a partir de las 20:15h."
                    }
                    uiState = LuzUiState.Error(mensaje = msg, esHoy = esHoy)
                    return@launch
                }

                val media = valoresCrudos.map { it.precioMwh / 1000.0 }.average()

                // 5. Transformamos los DTOs crudos en nuestros modelos limpios de UI
                val listaProcesada = valoresCrudos.map { dto ->
                    // Parseamos el datetime ISO ("2026-12-16T14:00:00.000+01:00") para sacar la hora
                    val fechaHoraParseada = OffsetDateTime.parse(dto.fechaHora)
                    val horaInt = fechaHoraParseada.hour
                    val horaFormateada = String.format("%02d:00", horaInt)
                    val precioEnKwh = dto.precioMwh / 1000.0

                    val preciosOrdenados = valoresCrudos.map { it.precioMwh / 1000.0 }.sorted()
                    // Cogemos el tercer precio más barato como límite (ej: si son 0.10, 0.11, 0.12 -> el límite es 0.12)
                    val precioCorteTop3 = preciosOrdenados.take(3).lastOrNull() ?: 0.0

                    HoraPrecioUi(
                        horaTexto = horaFormateada,
                        horaNumerica = horaInt,
                        precioKwh = precioEnKwh,
                        esBarata = precioEnKwh <= media,
                        // Marcamos como Top 3 si su precio es menor o igual al tercero más barato
                        esTop3Barata = precioEnKwh <= precioCorteTop3
                    )
                }

                // Calculamos la "hora actual" si estamos viendo los precios de hoy
                val actual = if (esHoy) {
                    val horaDelReloj = LocalTime.now().hour
                    listaProcesada.find { it.horaNumerica == horaDelReloj }
                } else {
                    null
                }

                val masBarata = listaProcesada.minByOrNull { it.precioKwh }
                val masCara = listaProcesada.maxByOrNull { it.precioKwh }

                uiState = LuzUiState.Exito(
                    listaHoras = listaProcesada,
                    horaActual = actual,
                    horaMasBarata = masBarata,
                    horaMasCara = masCara,
                    precioMedio = media,
                    esHoy = esHoy
                )


            } catch (e: Exception) {
                val msg = when {
                    e is UnknownHostException -> "No tienes conexión a Internet.\nComprueba tu Wi-Fi o datos móviles e inténtalo de nuevo."
                    e is SocketTimeoutException -> "El servidor de Red Eléctrica tarda demasiado en responder.\nInténtalo en unos segundos."
                    !esHoy -> "Aún no hay precios publicados para mañana (disponibles a partir de las 20:15h)."
                    else -> "Ha ocurrido un error inesperado al obtener los precios."
                }
                uiState = LuzUiState.Error(mensaje = msg, esHoy = esHoy)
            }
        }
    }
}