package com.example.proyecto_cloro.data.repository

import androidx.room.withTransaction
import com.example.proyecto_cloro.data.local.BaseDatosCloro
import com.example.proyecto_cloro.data.local.entity.AccionCorrectivaEntity
import com.example.proyecto_cloro.data.local.entity.MedicionEntity
import com.example.proyecto_cloro.data.local.entity.PuntoControlEntity
import com.example.proyecto_cloro.data.model.AccionCorrectivaRequest
import com.example.proyecto_cloro.data.model.AccionCorrectivaRespuesta
import com.example.proyecto_cloro.data.model.ActualizarMedicionRequest
import com.example.proyecto_cloro.data.model.CierreAccionRequest
import com.example.proyecto_cloro.data.model.MedicionRequest
import com.example.proyecto_cloro.data.model.MedicionRespuesta
import com.example.proyecto_cloro.data.model.PuntoControlRequest
import com.example.proyecto_cloro.data.model.PuntoControlRespuesta
import com.example.proyecto_cloro.data.remote.CloroApiClient
import com.example.proyecto_cloro.domain.model.AccionCorrectiva
import com.example.proyecto_cloro.domain.model.Medicion
import com.example.proyecto_cloro.domain.model.PuntoControl
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MedicionRepository(private val database: BaseDatosCloro) {
    private val api = CloroApiClient.api
    private val medicionesDao = database.medicionDao()
    private val puntosDao = database.puntoControlDao()
    private val accionesDao = database.accionCorrectivaDao()

    val mediciones: Flow<List<Medicion>> = medicionesDao.obtenerTodas().map { registros ->
        registros.map { it.toDomain() }
    }

    val puntos: Flow<List<PuntoControl>> = puntosDao.obtenerTodos().map { registros ->
        registros.map { it.toDomain() }
    }

    val acciones: Flow<List<AccionCorrectiva>> = accionesDao.obtenerTodas().map { registros ->
        registros.map { it.toDomain() }
    }

    suspend fun sincronizarDesdeServidor(): List<MedicionRespuesta> {
        val puntosRemotos = api.obtenerPuntos()
        val medicionesRemotas = api.obtenerMediciones()
        val accionesRemotas = api.obtenerAcciones()
        database.withTransaction {
            accionesDao.eliminarTodas()
            medicionesDao.eliminarTodas()
            puntosDao.eliminarTodos()
            accionesDao.guardarDesdeApi(accionesRemotas.map { it.toEntity() })
            medicionesDao.guardarDesdeApi(medicionesRemotas.map { it.toEntity() })
            puntosDao.guardarDesdeApi(puntosRemotos.map { it.toEntity() })
        }
        return medicionesRemotas
    }

    suspend fun guardarMedicion(medicion: Medicion): Int {
        val respuesta = api.crearMedicion(medicion.toRequest())
        medicionesDao.guardarDesdeApi(listOf(respuesta.toEntity()))
        return respuesta.id
    }

    suspend fun actualizarMedicion(medicion: Medicion) {
        val respuesta = api.actualizarMedicion(
            medicion.id,
            ActualizarMedicionRequest(
                cloro = medicion.cloro,
                ph = medicion.ph,
                temperatura = medicion.temperatura,
                turbidez = medicion.turbidez,
                fecha = medicion.fecha
            )
        )
        medicionesDao.guardarDesdeApi(listOf(respuesta.toEntity()))
    }

    suspend fun eliminarMedicion(id: Int) {
        api.eliminarMedicion(id)
        medicionesDao.eliminarPorId(id)
    }

    suspend fun agregarPunto(punto: PuntoControl): Boolean {
        val respuesta = api.crearPunto(punto.toRequest())
        puntosDao.guardarDesdeApi(listOf(respuesta.toEntity()))
        return true
    }

    suspend fun actualizarPunto(punto: PuntoControl) {
        val respuesta = api.actualizarPunto(punto.id, punto.toRequest())
        puntosDao.guardarDesdeApi(listOf(respuesta.toEntity()))
    }

    suspend fun eliminarPunto(id: Int) {
        api.eliminarPunto(id)
        puntosDao.eliminarPorId(id)
    }

    suspend fun guardarAccion(accion: AccionCorrectiva) {
        val respuesta = api.crearAccion(accion.toRequest())
        accionesDao.guardarDesdeApi(listOf(respuesta.toEntity()))
    }

    suspend fun actualizarAccion(accion: AccionCorrectiva) {
        val respuesta = api.actualizarAccion(accion.medicionId, accion.toRequest())
        accionesDao.guardarDesdeApi(listOf(respuesta.toEntity()))
    }

    suspend fun eliminarAccion(medicionId: Int) {
        api.eliminarAccion(medicionId)
        accionesDao.eliminarPorMedicionId(medicionId)
    }

    suspend fun cerrarAccion(medicionId: Int, fechaCierre: String, validador: String) {
        val respuesta = api.cerrarAccion(
            medicionId,
            CierreAccionRequest(fechaCierre, validador)
        )
        accionesDao.guardarDesdeApi(listOf(respuesta.toEntity()))
    }
}

private fun Medicion.toRequest() = MedicionRequest(
    granja = granja,
    galpon = galpon,
    codigoPunto = codigoPunto,
    ubicacion = ubicacion,
    tipoPunto = tipoPunto,
    punto = punto,
    cloro = cloro,
    ph = ph,
    temperatura = temperatura,
    turbidez = turbidez,
    fecha = fecha
)

private fun MedicionRespuesta.toEntity() = MedicionEntity(
    id = id,
    granja = granja,
    galpon = galpon,
    codigoPunto = codigoPunto,
    ubicacion = ubicacion,
    tipoPunto = tipoPunto,
    punto = punto,
    cloro = cloro,
    ph = ph,
    temperatura = temperatura,
    turbidez = turbidez,
    fecha = fecha,
    sincronizacionPendiente = sincronizacionPendiente
)

private fun MedicionEntity.toDomain() = Medicion(
    id = id,
    granja = granja,
    galpon = galpon,
    codigoPunto = codigoPunto,
    ubicacion = ubicacion,
    tipoPunto = tipoPunto,
    punto = punto,
    cloro = cloro,
    ph = ph,
    temperatura = temperatura,
    turbidez = turbidez,
    fecha = fecha,
    sincronizacionPendiente = sincronizacionPendiente
)

private fun PuntoControl.toRequest() = PuntoControlRequest(
    granja = granja,
    galpon = galpon,
    codigo = codigo,
    ubicacion = ubicacion,
    tipo = tipo,
    nombre = nombre
)

private fun PuntoControlRespuesta.toEntity() = PuntoControlEntity(
    id = id,
    granja = granja,
    galpon = galpon,
    codigo = codigo,
    ubicacion = ubicacion,
    tipo = tipo,
    nombre = nombre
)

private fun PuntoControlEntity.toDomain() = PuntoControl(
    id = id,
    granja = granja,
    galpon = galpon,
    codigo = codigo,
    ubicacion = ubicacion,
    tipo = tipo,
    nombre = nombre
)

private fun AccionCorrectiva.toRequest() = AccionCorrectivaRequest(
    medicionId = medicionId,
    descripcion = descripcion,
    responsable = responsable,
    fecha = fecha,
    fotoUri = fotoUri,
    cerrada = cerrada,
    fechaCierre = fechaCierre,
    medicionBaseId = medicionBaseId,
    validador = validador
)

private fun AccionCorrectivaRespuesta.toEntity() = AccionCorrectivaEntity(
    medicionId = medicionId,
    descripcion = descripcion,
    responsable = responsable,
    fecha = fecha,
    fotoUri = fotoUri,
    cerrada = cerrada,
    fechaCierre = fechaCierre,
    medicionBaseId = medicionBaseId,
    validador = validador
)

private fun AccionCorrectivaEntity.toDomain() = AccionCorrectiva(
    medicionId = medicionId,
    descripcion = descripcion,
    responsable = responsable,
    fecha = fecha,
    fotoUri = fotoUri,
    cerrada = cerrada,
    fechaCierre = fechaCierre,
    medicionBaseId = medicionBaseId,
    validador = validador
)
