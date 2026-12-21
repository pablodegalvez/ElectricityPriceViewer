package com.proyecto.ahorraenluzsimple.ui

// Modelo limpio para nuestra interfaz (cada fila de la lista)
data class HoraPrecioUi(
    val horaTexto: String,     // Ej: "14:00"
    val horaNumerica: Int,     // Ej: 14 (nos servirá para saber qué hora es ahora)
    val precioKwh: Double,     // Ej: 0.19413
    val esBarata: Boolean,      // True si está por debajo de la media del día
    val esTop3Barata: Boolean
)

// Representa los 3 estados posibles en los que puede estar nuestra pantalla
sealed interface LuzUiState {
    data object Cargando : LuzUiState
    data class Exito(
        val listaHoras: List<HoraPrecioUi>,
        val horaActual: HoraPrecioUi?,
        val horaMasBarata: HoraPrecioUi?,
        val horaMasCara: HoraPrecioUi?,
        val precioMedio: Double,
        val esHoy: Boolean
    ) : LuzUiState
    data class Error(
        val mensaje: String,
        val esHoy: Boolean
    ) : LuzUiState
}