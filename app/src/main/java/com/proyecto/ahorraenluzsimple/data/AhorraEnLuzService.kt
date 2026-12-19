package com.proyecto.ahorraenluzsimple.data

import retrofit2.http.GET
import retrofit2.http.Query

interface AhorraEnLuzService {

    // Definimos una petición HTTP GET a la ruta exacta del JSON
    @GET("es/datos/mercados/precios-mercados-tiempo-real")
    suspend fun obtenerPreciosLuz(
        @Query("start_date") fechaInicio: String,
        @Query("end_date") fechaFin: String,
        @Query("time_trunc") agrupacion: String = "hour"
    ): ReeResponseDTO

}