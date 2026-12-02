package com.example.proyecto_cloro.data.auth

import com.example.proyecto_cloro.data.model.InicioSesionRespuesta
import com.example.proyecto_cloro.domain.model.RolUsuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AutenticacionDemoTest {
    @Test
    fun convierteLaRespuestaRemotaEnUnaSesionConRolYToken() {
        val sesion = AutenticacionDemo.crearSesion(
            InicioSesionRespuesta(
                token = "token-de-prueba",
                correo = "supervisor1@demo.cloro",
                rol = "SUPERVISOR",
                granjas = setOf("Granja 1")
            )
        )

        assertEquals(RolUsuario.SUPERVISOR, sesion.rol)
        assertEquals(setOf("Granja 1"), sesion.granjasAsignadas)
        assertEquals("token-de-prueba", sesion.token)
        assertTrue(sesion.rol.puedeAdministrarCatalogo)
    }
}
