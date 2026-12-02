package com.example.proyecto_cloro.data.remote

import com.example.proyecto_cloro.BuildConfig
import com.example.proyecto_cloro.data.model.AccionCorrectivaRequest
import com.example.proyecto_cloro.data.model.AccionCorrectivaRespuesta
import com.example.proyecto_cloro.data.model.ActualizarMedicionRequest
import com.example.proyecto_cloro.data.model.CierreAccionRequest
import com.example.proyecto_cloro.data.model.InicioSesionRequest
import com.example.proyecto_cloro.data.model.InicioSesionRespuesta
import com.example.proyecto_cloro.data.model.MedicionRequest
import com.example.proyecto_cloro.data.model.MedicionRespuesta
import com.example.proyecto_cloro.data.model.PuntoControlRequest
import com.example.proyecto_cloro.data.model.PuntoControlRespuesta
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path

interface CloroApi {
    @POST("auth/login")
    suspend fun iniciarSesion(@Body request: InicioSesionRequest): InicioSesionRespuesta

    @GET("puntos")
    suspend fun obtenerPuntos(): List<PuntoControlRespuesta>

    @POST("puntos")
    suspend fun crearPunto(@Body request: PuntoControlRequest): PuntoControlRespuesta

    @PUT("puntos/{id}")
    suspend fun actualizarPunto(
        @Path("id") id: Int,
        @Body request: PuntoControlRequest
    ): PuntoControlRespuesta

    @DELETE("puntos/{id}")
    suspend fun eliminarPunto(@Path("id") id: Int)

    @GET("mediciones")
    suspend fun obtenerMediciones(): List<MedicionRespuesta>

    @POST("mediciones")
    suspend fun crearMedicion(@Body request: MedicionRequest): MedicionRespuesta

    @PUT("mediciones/{id}")
    suspend fun actualizarMedicion(
        @Path("id") id: Int,
        @Body request: ActualizarMedicionRequest
    ): MedicionRespuesta

    @DELETE("mediciones/{id}")
    suspend fun eliminarMedicion(@Path("id") id: Int)

    @GET("acciones")
    suspend fun obtenerAcciones(): List<AccionCorrectivaRespuesta>

    @POST("acciones")
    suspend fun crearAccion(@Body request: AccionCorrectivaRequest): AccionCorrectivaRespuesta

    @PUT("acciones/{medicionId}")
    suspend fun actualizarAccion(
        @Path("medicionId") medicionId: Int,
        @Body request: AccionCorrectivaRequest
    ): AccionCorrectivaRespuesta

    @DELETE("acciones/{medicionId}")
    suspend fun eliminarAccion(@Path("medicionId") medicionId: Int)

    @PATCH("acciones/{medicionId}/cierre")
    suspend fun cerrarAccion(
        @Path("medicionId") medicionId: Int,
        @Body request: CierreAccionRequest
    ): AccionCorrectivaRespuesta
}

object TokenApi {
    @Volatile
    private var token: String? = null

    fun actualizar(nuevoToken: String) {
        token = nuevoToken
    }

    fun limpiar() {
        token = null
    }

    fun encabezado(): String? = token
}

object CloroApiClient {
    val api: CloroApi by lazy {
        val baseUrl = BuildConfig.API_BASE_URL
        require(baseUrl.endsWith('/')) { "API_BASE_URL debe terminar en /" }
        val cliente = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request: Request = chain.request().newBuilder().apply {
                    TokenApi.encabezado()?.let { header("Authorization", "Bearer $it") }
                }.build()
                chain.proceed(request)
            }
            .build()

        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(cliente)
            .addConverterFactory(
                GsonConverterFactory.create(GsonBuilder().serializeNulls().create())
            )
            .build()
            .create(CloroApi::class.java)
    }
}
