
package com.example.corpaliv

import com.example.corpaliv.validation.SolicitudValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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

    @Test
    fun validaEdadEnLosLimitesYRechazaValoresFueraDelRango() {
        assertNull(SolicitudValidator.validarEdad("18"))
        assertNull(SolicitudValidator.validarEdad("120"))
        assertNotNull(SolicitudValidator.validarEdad("17"))
        assertNotNull(SolicitudValidator.validarEdad("121"))
        assertNotNull(SolicitudValidator.validarEdad("dieciocho"))
    }

    @Test
    fun telefonoEsOpcionalSiNoAceptaContactoYValidoSiTieneOchoDigitos() {
        assertNull(SolicitudValidator.validarTelefono("", aceptaContacto = false))
        assertNull(SolicitudValidator.validarTelefono("+56 9 1234 5678", aceptaContacto = true))
        assertNotNull(SolicitudValidator.validarTelefono("1234567", aceptaContacto = true))
    }

    @Test
    fun fechaRechazaFormatoImposibleYAceptaUnaFechaFutura() {
        assertNotNull(SolicitudValidator.validarFecha("31/02/2099"))
        assertNull(SolicitudValidator.validarFecha("31/12/2099"))
    }

    @Test
    fun formularioValidaTodosLosCamposYNombreDeUnCaracter() {
        val errores = SolicitudValidator.validar(
            nombre = "A",
            correo = "correo",
            edad = "17",
            fecha = "fecha",
            motivo = "corto",
            aceptaContacto = true,
            telefono = ""
        )
        assertFalse(errores.esValido())
        assertNotNull(errores.nombre)
        assertNotNull(errores.correo)
        assertNotNull(errores.edad)
        assertNotNull(errores.fecha)
        assertNotNull(errores.telefono)
        assertNotNull(errores.motivo)
    }
}
