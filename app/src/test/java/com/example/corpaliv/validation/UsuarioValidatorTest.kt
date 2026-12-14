package com.example.corpaliv.validation

import com.example.corpaliv.model.RolUsuario
import org.junit.Assert.*
import org.junit.Test

class UsuarioValidatorTest {

    @Test
    fun registroValidoAceptaRolesPublicosYNormalizaLosCamposEnElDominio() {
        val errores = UsuarioValidator.validarRegistro(
            nombre = "María López",
            correo = "maria@example.cl",
            clave = "clave123",
            direccion = "Av. Central 123",
            rol = RolUsuario.DONANTE
        )

        assertTrue(UsuarioValidator.esRegistroValido(errores))
        assertNull(errores.nombre)
        assertNull(errores.correo)
        assertNull(errores.clave)
        assertNull(errores.direccion)
    }

    @Test
    fun registroInvalidoReportaCadaCampoYBloqueaRolesPrivilegiados() {
        val errores = UsuarioValidator.validarRegistro(
            nombre = "A",
            correo = "correo-invalido",
            clave = "123456",
            direccion = "x",
            rol = RolUsuario.ADMIN
        )

        assertNotNull(errores.nombre)
        assertNotNull(errores.correo)
        assertNotNull(errores.clave)
        assertNotNull(errores.direccion)
        assertFalse(UsuarioValidator.esRegistroValido(errores))
    }

    @Test
    fun loginPermiteClaveSimplePeroExigeCorreoYLongitudMinima() {
        assertTrue(UsuarioValidator.validarLogin("a@b.cl", "123456").esValido())
        val errores = UsuarioValidator.validarLogin("a", "123")
        assertNotNull(errores.correo)
        assertNotNull(errores.clave)
        assertFalse(errores.esValido())
    }

    @Test
    fun perfilSoloExigeClavesCuandoSeSolicitaUnCambio() {
        assertTrue(
            UsuarioValidator.validarPerfil(
                "María López", "maria@example.cl", "Av. Central", "", ""
            ).esValido()
        )

        val errores = UsuarioValidator.validarPerfil(
            "María López", "maria@example.cl", "Av. Central", "", "nueva123"
        )
        assertNotNull(errores.claveActual)
        assertNull(errores.nuevaClave)
        assertFalse(errores.esValido())
    }

    @Test
    fun recuperacionValidaCorreoNombreCodigoYCambioDeClave() {
        assertNull(UsuarioValidator.validarSolicitudRecuperacion("a@b.cl", "Ana").correo)
        assertNotNull(UsuarioValidator.validarSolicitudRecuperacion("mal", " ").nombreVerificacion)
        val errores = UsuarioValidator.validarConfirmacionRecuperacion("a@b.cl", "12x", "clave123")
        assertNotNull(errores.codigo)
        assertNull(errores.nuevaClave)
        assertNull(UsuarioValidator.validarConfirmacionRecuperacion("a@b.cl", "123456", "clave123").codigo)
    }
}
