package com.proyecto.ahorraenluzsimple.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // La URL base del servidor de donde descargaremos los precios
    private const val BASE_URL = "https://apidatos.ree.es/"

    // El bloque 'by lazy' hace que este objeto solo se cree la primera vez que alguien lo use
    val apiService: AhorraEnLuzService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            // Le añadimos el convertidor Gson para que parsee los JSON de forma automática
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            // Aquí le pedimos a Retrofit que genere la implementación real de nuestra interfaz
            .create(AhorraEnLuzService::class.java)
    }

}