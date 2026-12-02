package com.example.proyecto_cloro.data.model

data class InicioSesionRequest(
    val correo: String,
    val clave: String
)

data class InicioSesionRespuesta(
    val token: String,
    val correo: String,
    val rol: String,
    val granjas: Set<String>
)

data class PuntoControlRequest(
    val granja: String,
    val galpon: String,
    val codigo: String,
    val ubicacion: String,
    val tipo: String,
    val nombre: String
)

data class PuntoControlRespuesta(
    val id: Int,
    val granja: String,
    val galpon: String,
    val codigo: String,
    val ubicacion: String,
    val tipo: String,
    val nombre: String
)

data class MedicionRequest(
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
    val fecha: String
)

data class ActualizarMedicionRequest(
    val cloro: Double,
    val ph: Double?,
    val temperatura: Double?,
    val turbidez: Double?,
    val fecha: String
)

data class AccionCorrectivaRequest(
    val medicionId: Int,
    val descripcion: String,
    val responsable: String,
    val fecha: String,
    val fotoUri: String?,
    val cerrada: Boolean,
    val fechaCierre: String?,
    val medicionBaseId: Int,
    val validador: String?
)

data class CierreAccionRequest(
    val fechaCierre: String,
    val validador: String
)

data class AccionCorrectivaRespuesta(
    val medicionId: Int,
    val descripcion: String,
    val responsable: String,
    val fecha: String,
    val fotoUri: String?,
    val cerrada: Boolean,
    val fechaCierre: String?,
    val medicionBaseId: Int,
    val validador: String?
)

data class ErrorApi(val mensaje: String?)
