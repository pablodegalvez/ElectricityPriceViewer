package com.proyecto.ahorraenluzsimple.data

import com.google.gson.annotations.SerializedName

data class ReeResponseDTO(
    @SerializedName("included")
    val included: List<IndicadorDTO>
)

data class IndicadorDTO(
    @SerializedName("id")
    val id: String,

    @SerializedName("attributes")
    val attributes: AtributosDTO
)

data class AtributosDTO(
    @SerializedName("title")
    val title: String,

    @SerializedName("values")
    val values: List<ValorHoraDTO>
)

data class ValorHoraDTO(
    @SerializedName("value")
    val precioMwh: Double,

    @SerializedName("datetime")
    val fechaHora: String
)
