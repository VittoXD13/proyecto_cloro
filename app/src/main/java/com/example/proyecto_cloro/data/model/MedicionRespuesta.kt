package com.example.proyecto_cloro.data.model

data class MedicionRespuesta(
    val id: Int,
    val granja: String,
    val galpon: String,
    val codigoPunto: String,
    val ubicacion: String,
    val tipoPunto: String,
    val punto: String,
    val cloro: Double,
    val ph: Double?,
    val temperatura: Double?,
    val turbidez: Double?,
    val fecha: String,
    val sincronizacionPendiente: Boolean = false
)