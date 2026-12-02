package com.example.proyecto_cloro.data.model

data class GeocodificacionRespuesta(
    val results: List<LugarGeocodificado>?
)

data class LugarGeocodificado(
    val name: String,
    val admin1: String?,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

data class ClimaActualRespuesta(
    val current: CondicionesActuales?
)

data class CondicionesActuales(
    val time: String,
    val temperature_2m: Double,
    val relative_humidity_2m: Int,
    val precipitation: Double,
    val wind_speed_10m: Double
)
