package com.example.proyecto_cloro.data.auth

import com.example.proyecto_cloro.domain.model.RolUsuario
import com.example.proyecto_cloro.domain.model.SesionDemo
import com.example.proyecto_cloro.data.model.InicioSesionRequest
import com.example.proyecto_cloro.data.model.InicioSesionRespuesta
import com.example.proyecto_cloro.data.remote.CloroApiClient
import com.example.proyecto_cloro.data.remote.TokenApi
import retrofit2.HttpException
import java.io.IOException

sealed interface ResultadoInicioSesion {
    data class Exitoso(val sesion: SesionDemo) : ResultadoInicioSesion
    data object CredencialesInvalidas : ResultadoInicioSesion
    data class Error(val mensaje: String) : ResultadoInicioSesion
}

object AutenticacionDemo {
    const val CLAVE_DEMO = "cloro1234"

    suspend fun iniciarSesion(correo: String, clave: String): ResultadoInicioSesion {
        return try {
            val respuesta = CloroApiClient.api.iniciarSesion(
                InicioSesionRequest(correo.trim(), clave)
            )
            TokenApi.actualizar(respuesta.token)
            ResultadoInicioSesion.Exitoso(crearSesion(respuesta))
        } catch (error: HttpException) {
            if (error.code() == 401) {
                ResultadoInicioSesion.CredencialesInvalidas
            } else {
                ResultadoInicioSesion.Error("El servidor respondió con error ${error.code()}.")
            }
        } catch (error: IOException) {
            ResultadoInicioSesion.Error(
                "No se pudo conectar con el backend. Verifica que esté iniciado y accesible."
            )
        }
    }

    internal fun crearSesion(respuesta: InicioSesionRespuesta) = SesionDemo(
        correo = respuesta.correo,
        rol = RolUsuario.valueOf(respuesta.rol),
        granjasAsignadas = respuesta.granjas,
        token = respuesta.token
    )
}
