package com.example.proyecto_cloro.data.remote

import com.example.proyecto_cloro.data.model.ClimaActualRespuesta
import com.example.proyecto_cloro.data.model.GeocodificacionRespuesta
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiGeocodificacionExterna {
    @GET("v1/search")
    suspend fun buscarLugar(
        @Query("name") nombre: String,
        @Query("count") cantidad: Int = 1,
        @Query("language") idioma: String = "es",
        @Query("format") formato: String = "json"
    ): GeocodificacionRespuesta
}

interface ApiClimaExterna {
    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String =
            "temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m",
        @Query("timezone") zonaHoraria: String = "auto"
    ): ClimaActualRespuesta
}

object ClimaExternoClient {
    val geocodificacion: ApiGeocodificacionExterna by lazy {
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiGeocodificacionExterna::class.java)
    }

    val clima: ApiClimaExterna by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiClimaExterna::class.java)
    }
}
