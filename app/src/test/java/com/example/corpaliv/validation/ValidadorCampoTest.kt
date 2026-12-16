package com.example.corpaliv.validation

import org.junit.Assert.*
import org.junit.Test

class ValidadorCampoTest {

    @Test
    fun nombreRechazaVacioYLongitudMenorAlMinimo() {
        val validador = ValidadorNombre()
        assertNotNull(validador.validar("  "))
        assertNotNull(validador.validar("Lu"))
        assertNull(validador.validar("  Luca Buitano  "))
    }

    @Test
    fun correoVerificaEstructuraBasicaYTrim() {
        val validador = ValidadorCorreo()
        assertNull(validador.validar("  luca@example.cl  "))
        assertNotNull(validador.validar("luca@"))
        assertNotNull(validador.validar("luca@example"))
    }

    @Test
    fun claveComplejaRequiereLetraNumeroYLargoMinimo() {
        val compleja = ValidadorClave(exigirComplejidad = true)
        assertNotNull(compleja.validar("123456"))
        assertNotNull(compleja.validar("abcde"))
        assertNull(compleja.validar("clave123"))
        assertNull(ValidadorClave(exigirComplejidad = false).validar("123456"))
    }

    @Test
    fun telefonoOpcionalNoValidaFormatoYObligatorioCuentaDigitos() {
        assertNull(ValidadorTelefono(obligatorio = false).validar("texto"))
        assertNotNull(ValidadorTelefono(obligatorio = true).validar(" "))
        assertNotNull(ValidadorTelefono(obligatorio = true).validar("123-4567"))
        assertNull(ValidadorTelefono(obligatorio = true).validar("+56 9 1234 5678"))
    }

    @Test
    fun codigoRecuperacionExigeSeisDigitosExactos() {
        val validador = ValidadorCodigoRecuperacion()
        assertNotNull(validador.validar("12345"))
        assertNotNull(validador.validar("12345x"))
        assertNotNull(validador.validar("1234567"))
        assertNull(validador.validar(" 123456 "))
    }
}
