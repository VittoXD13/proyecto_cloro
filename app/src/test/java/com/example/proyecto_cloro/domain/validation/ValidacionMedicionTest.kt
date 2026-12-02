package com.example.proyecto_cloro.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionMedicionTest {
    @Test
    fun aceptaComaDecimalYParametrosOpcionalesVacios() {
        val resultado = validarMedicion("3,50", "", "", "")

        assertTrue(resultado.esValido)
        assertEquals(3.5, resultado.cloro!!, 0.0)
    }

    @Test
    fun informaErroresPorCampoIncluyendoValoresFueraDeRango() {
        val resultado = validarMedicion("11", "15", "", "-1")

        assertFalse(resultado.esValido)
        assertTrue(resultado.errores.containsKey(CampoMedicion.CLORO))
        assertTrue(resultado.errores.containsKey(CampoMedicion.PH))
        assertTrue(resultado.errores.containsKey(CampoMedicion.TURBIDEZ))
    }

    @Test
    fun aceptaExtremosValidosDeCadaParametro() {
        val minimo = validarMedicion("0", "0", "-50", "0")
        val maximo = validarMedicion("10", "14", "100", "500")

        assertTrue(minimo.esValido)
        assertTrue(maximo.esValido)
        assertEquals(0.0, minimo.cloro!!, 0.0)
        assertEquals(10.0, maximo.cloro!!, 0.0)
    }

    @Test
    fun rechazaTextoNoNumericoNanYValoresInvalidosDeTemperatura() {
        val resultado = validarMedicion("NaN", "sin dato", "101", "-0.1")

        assertFalse(resultado.esValido)
        assertTrue(resultado.errores.keys.containsAll(CampoMedicion.entries))
    }

    @Test
    fun requiereCloroPeroPermiteParametrosOpcionalesVacios() {
        val resultado = validarMedicion("", "", "", "")

        assertFalse(resultado.esValido)
        assertEquals(setOf(CampoMedicion.CLORO), resultado.errores.keys)
    }
}
