package com.example.proyecto_cloro.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_cloro.data.local.BaseDatosCloro
import com.example.proyecto_cloro.data.remote.TokenApi
import com.example.proyecto_cloro.data.repository.MedicionRepository
import com.example.proyecto_cloro.domain.estado.obtenerEstado
import com.example.proyecto_cloro.domain.model.AccionCorrectiva
import com.example.proyecto_cloro.domain.model.Medicion
import com.example.proyecto_cloro.domain.model.PuntoControl
import com.example.proyecto_cloro.domain.model.RolUsuario
import com.example.proyecto_cloro.domain.model.SesionDemo
import com.example.proyecto_cloro.notifications.NotificacionHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MedicionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MedicionRepository(
        BaseDatosCloro.obtenerInstancia(application)
    )
    private var sesionActual: SesionDemo? = null
    private var sincronizacionJob: Job? = null
    private var ultimoIdSincronizado: Int? = null
    private val _errorMensaje = MutableStateFlow<String?>(null)
    val errorMensaje: StateFlow<String?> = _errorMensaje.asStateFlow()

    val mediciones = repository.mediciones.flowOn(kotlinx.coroutines.Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    val puntos = repository.puntos.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    val acciones = repository.acciones.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun iniciarSesion(sesion: SesionDemo) {
        sesionActual = sesion
        TokenApi.actualizar(sesion.token)
        ultimoIdSincronizado = null
        sincronizacionJob?.cancel()
        sincronizacionJob = viewModelScope.launch {
            while (isActive) {
                try {
                    val medicionesRemotas = repository.sincronizarDesdeServidor()
                    val idAnterior = ultimoIdSincronizado
                    if (idAnterior != null) {
                        medicionesRemotas
                            .filter {
                                it.id > idAnterior &&
                                    it.granja in sesion.granjasAsignadas &&
                                    obtenerEstado(it.cloro) == "CRÍTICO"
                            }
                            .forEach {
                                NotificacionHelper.mostrarAlertaCloro(
                                    context = getApplication<Application>().applicationContext,
                                    granja = it.granja,
                                    punto = it.punto,
                                    cloro = it.cloro,
                                    estado = obtenerEstado(it.cloro)
                                )
                            }
                    }
                    medicionesRemotas.maxOfOrNull { it.id }?.let { idMaximo ->
                        ultimoIdSincronizado = maxOf(ultimoIdSincronizado ?: idMaximo, idMaximo)
                    }
                    _errorMensaje.value = null
                } catch (error: HttpException) {
                    informarError(error)
                } catch (error: IOException) {
                    informarError(error)
                }
                delay(5 * 60 * 1000L)
            }
        }
    }

    fun cerrarSesion() {
        sincronizacionJob?.cancel()
        sincronizacionJob = null
        sesionActual = null
        ultimoIdSincronizado = null
        TokenApi.limpiar()
    }

    fun limpiarError() {
        _errorMensaje.value = null
    }

    fun guardar(medicion: Medicion, alCompletar: () -> Unit = {}) {
        val sesion = sesionActual
        check(
            sesion?.rol == RolUsuario.OPERARIO &&
                medicion.granja in sesion.granjasAsignadas
        ) { "La sesión no tiene permiso para registrar mediciones en esta granja." }
        ejecutarOperacion(onSuccess = {
            val estado = obtenerEstado(medicion.cloro)
            if (estado != "NORMAL") {
                NotificacionHelper.mostrarAlertaCloro(
                    context = getApplication<Application>().applicationContext,
                    granja = medicion.granja,
                    punto = medicion.punto,
                    cloro = medicion.cloro,
                    estado = estado
                )
            }
            alCompletar()
        }) {
            val id = repository.guardarMedicion(medicion)
            ultimoIdSincronizado = maxOf(ultimoIdSincronizado ?: id, id)
        }
    }

    fun actualizarMedicion(medicion: Medicion, alCompletar: () -> Unit = {}) {
        val sesion = sesionActual
        check(
            sesion?.rol == RolUsuario.OPERARIO &&
                medicion.id > 0 &&
                medicion.granja in sesion.granjasAsignadas
        ) { "La sesión no tiene permiso para editar mediciones en esta granja." }
        ejecutarOperacion(onSuccess = alCompletar) {
            repository.actualizarMedicion(medicion)
        }
    }

    fun eliminarMedicion(medicion: Medicion, alCompletar: () -> Unit = {}) {
        val sesion = sesionActual
        check(
            sesion?.rol == RolUsuario.OPERARIO &&
                medicion.id > 0 &&
                medicion.granja in sesion.granjasAsignadas
        ) { "La sesión no tiene permiso para eliminar mediciones en esta granja." }
        ejecutarOperacion(onSuccess = alCompletar) {
            repository.eliminarMedicion(medicion.id)
        }
    }

    fun agregarPunto(punto: PuntoControl, alCompletar: (Boolean) -> Unit) {
        val sesion = sesionActual
        check(
            sesion?.rol == RolUsuario.SUPERVISOR &&
                punto.granja in sesion.granjasAsignadas
        ) { "La sesión no tiene permiso para administrar este punto." }
        if (punto.id == 0) {
            ejecutarOperacion(
                onSuccess = { alCompletar(true) },
                onFailure = { alCompletar(false) }
            ) {
                repository.agregarPunto(punto)
            }
        } else {
            ejecutarOperacion(
                onSuccess = { alCompletar(true) },
                onFailure = { alCompletar(false) }
            ) {
                repository.actualizarPunto(punto)
            }
        }
    }

    fun eliminarPunto(punto: PuntoControl, alCompletar: (Boolean) -> Unit) {
        val sesion = sesionActual
        check(
            sesion?.rol == RolUsuario.SUPERVISOR &&
                punto.granja in sesion.granjasAsignadas
        ) { "La sesión no tiene permiso para administrar este punto." }
        ejecutarOperacion(
            onSuccess = { alCompletar(true) },
            onFailure = { alCompletar(false) }
        ) {
            repository.eliminarPunto(punto.id)
        }
    }

    fun guardarAccion(accion: AccionCorrectiva, alCompletar: () -> Unit = {}) {
        val sesion = sesionActual
        val medicion = mediciones.value.firstOrNull { it.id == accion.medicionId }
        check(
            sesion?.rol in setOf(RolUsuario.OPERARIO, RolUsuario.SUPERVISOR) &&
                medicion?.granja in sesion?.granjasAsignadas.orEmpty()
        ) { "La sesión no tiene permiso para registrar esta acción correctiva." }
        ejecutarOperacion(onSuccess = alCompletar) {
            repository.guardarAccion(accion)
        }
    }

    fun cerrarAccion(medicionId: Int, fechaCierre: String, validador: String) {
        val sesion = checkNotNull(sesionActual) { "No hay una sesión activa." }
        val accion = checkNotNull(acciones.value.firstOrNull { it.medicionId == medicionId }) {
            "La alerta no tiene una acción correctiva registrada."
        }
        val medicion = checkNotNull(mediciones.value.firstOrNull { it.id == medicionId }) {
            "La medición de la alerta ya no está disponible."
        }
        check(
            sesion.rol == RolUsuario.SUPERVISOR &&
                medicion.granja in sesion.granjasAsignadas &&
                !accion.cerrada
        ) { "La sesión no puede validar esta alerta." }
        val lecturaMasReciente = mediciones.value
            .filter {
                it.id > accion.medicionBaseId &&
                    it.granja == medicion.granja &&
                    it.codigoPunto == medicion.codigoPunto
            }
            .maxByOrNull { it.id }
        check(lecturaMasReciente?.let { obtenerEstado(it.cloro) == "NORMAL" } == true) {
            "Se necesita una medición normal posterior a la acción correctiva para cerrar la alerta."
        }
        ejecutarOperacion {
            repository.cerrarAccion(medicionId, fechaCierre, validador)
        }
    }

    fun actualizarAccion(accion: AccionCorrectiva, alCompletar: () -> Unit = {}) {
        val sesion = sesionActual
        val medicion = mediciones.value.firstOrNull { it.id == accion.medicionId }
        check(
            sesion != null &&
                sesion.rol in setOf(RolUsuario.OPERARIO, RolUsuario.SUPERVISOR) &&
                medicion?.granja in sesion?.granjasAsignadas.orEmpty() &&
                !accion.cerrada &&
                (sesion.rol == RolUsuario.SUPERVISOR || accion.responsable == sesion.correo)
        ) { "La sesión no tiene permiso para editar esta acción correctiva." }
        ejecutarOperacion(onSuccess = alCompletar) {
            repository.actualizarAccion(accion)
        }
    }

    fun eliminarAccion(accion: AccionCorrectiva, alCompletar: () -> Unit = {}) {
        val sesion = sesionActual
        val medicion = mediciones.value.firstOrNull { it.id == accion.medicionId }
        check(
            sesion != null &&
                sesion.rol in setOf(RolUsuario.OPERARIO, RolUsuario.SUPERVISOR) &&
                medicion?.granja in sesion?.granjasAsignadas.orEmpty() &&
                !accion.cerrada &&
                (sesion.rol == RolUsuario.SUPERVISOR || accion.responsable == sesion.correo)
        ) { "La sesión no tiene permiso para eliminar esta acción correctiva." }
        ejecutarOperacion(onSuccess = alCompletar) {
            repository.eliminarAccion(accion.medicionId)
        }
    }

    private fun ejecutarOperacion(
        onSuccess: () -> Unit = {},
        onFailure: () -> Unit = {},
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                operation()
                _errorMensaje.value = null
                onSuccess()
            } catch (error: HttpException) {
                informarError(error)
                onFailure()
            } catch (error: IOException) {
                informarError(error)
                onFailure()
            }
        }
    }

    private fun informarError(error: HttpException) {
        _errorMensaje.value = when (error.code()) {
            401 -> "La sesión venció. Inicia sesión de nuevo."
            403 -> "Tu cuenta no tiene permisos para realizar esta acción."
            404 -> "No se encontró el registro solicitado."
            409 -> "El backend rechazó el cambio por un conflicto con los datos actuales."
            else -> "Error del backend (${error.code()}). Intenta nuevamente."
        }
    }

    private fun informarError(error: IOException) {
        _errorMensaje.value = "No se pudo conectar con el backend. Los datos locales siguen disponibles."
    }
}
