
package com.example.corpaliv

import com.example.corpaliv.validation.SolicitudValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SolicitudValidatorTest {

    @Test
    fun motivoVacio_debeMostrarError() {
        assertEquals(
            "Cuéntanos cómo te gustaría colaborar.",
            SolicitudValidator.validarMotivo("")
        )
    }

    @Test
    fun motivoConEspacios_debeMostrarError() {
        assertEquals(
            "Cuéntanos cómo te gustaría colaborar.",
            SolicitudValidator.validarMotivo("     ")
        )
    }

    @Test
    fun motivoDemasiadoCorto_debeMostrarError() {
        assertEquals(
            "El motivo debe tener al menos 10 caracteres.",
            SolicitudValidator.validarMotivo("Ayudar")
        )
    }

    @Test
    fun motivoConDiezCaracteres_debeSerValido() {
        assertNull(
            SolicitudValidator.validarMotivo("1234567890")
        )
    }

    @Test
    fun motivoValido_debeSerAceptado() {
        assertNull(
            SolicitudValidator.validarMotivo("Quiero ayudar")
        )
    }
}
