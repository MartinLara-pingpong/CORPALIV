package com.example.corpaliv.validation

import com.example.corpaliv.model.RolUsuario
import com.example.corpaliv.model.UsuarioErrores

data class LoginErrores(
    val correo: String? = null,
    val clave: String? = null
) {
    fun esValido(): Boolean = correo == null && clave == null
}

data class PerfilErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val direccion: String? = null,
    val claveActual: String? = null,
    val nuevaClave: String? = null
) {
    fun esValido(): Boolean =
        nombre == null && correo == null && direccion == null && claveActual == null && nuevaClave == null
}

data class RecuperacionErrores(
    val correo: String? = null,
    val nombreVerificacion: String? = null,
    val codigo: String? = null,
    val nuevaClave: String? = null
)

object UsuarioValidator {

    private val validadorNombre = ValidadorNombre()
    private val validadorCorreo = ValidadorCorreo()
    private val validadorClaveRegistro = ValidadorClave(exigirComplejidad = true)
    private val validadorClaveLogin = ValidadorClave(exigirComplejidad = false)
    private val validadorDireccion = ValidadorDireccion()
    private val validadorCodigo = ValidadorCodigoRecuperacion()

    fun validarRegistro(
        nombre: String,
        correo: String,
        clave: String,
        direccion: String,
        rol: RolUsuario = RolUsuario.DONANTE
    ): UsuarioErrores {
        val errorNombre = validadorNombre.validar(nombre)
        val errorCorreo = validadorCorreo.validar(correo)
        val errorClave = validadorClaveRegistro.validar(clave)
        val errorDireccion = validadorDireccion.validar(direccion)
        val errorRol = if (rol.esRolPublico()) null else "Selecciona un tipo de cuenta válido."

        return UsuarioErrores(
            nombre = errorNombre ?: errorRol,
            correo = errorCorreo,
            clave = errorClave,
            direccion = errorDireccion
        )
    }

    fun esRegistroValido(errores: UsuarioErrores): Boolean {
        return errores.nombre == null &&
                errores.correo == null &&
                errores.clave == null &&
                errores.direccion == null
    }

    fun validarLogin(correo: String, clave: String): LoginErrores {
        return LoginErrores(
            correo = validadorCorreo.validar(correo),
            clave = validadorClaveLogin.validar(clave)
        )
    }

    fun validarPerfil(
        nombre: String,
        correo: String,
        direccion: String,
        claveActual: String,
        nuevaClave: String
    ): PerfilErrores {
        val quiereCambiarClave = nuevaClave.isNotBlank() || claveActual.isNotBlank()
        return PerfilErrores(
            nombre = validadorNombre.validar(nombre),
            correo = validadorCorreo.validar(correo),
            direccion = validadorDireccion.validar(direccion),
            claveActual = if (quiereCambiarClave && claveActual.isBlank()) {
                "Ingresa tu contraseña actual para confirmar el cambio."
            } else null,
            nuevaClave = if (quiereCambiarClave) {
                validadorClaveRegistro.validar(nuevaClave)
            } else null
        )
    }

    fun validarSolicitudRecuperacion(correo: String, nombreVerificacion: String): RecuperacionErrores {
        return RecuperacionErrores(
            correo = validadorCorreo.validar(correo),
            nombreVerificacion = if (nombreVerificacion.isBlank()) {
                "Ingresa tu nombre registrado para verificar identidad."
            } else null
        )
    }

    fun validarConfirmacionRecuperacion(
        correo: String,
        codigo: String,
        nuevaClave: String
    ): RecuperacionErrores {
        return RecuperacionErrores(
            correo = validadorCorreo.validar(correo),
            codigo = validadorCodigo.validar(codigo),
            nuevaClave = validadorClaveRegistro.validar(nuevaClave)
        )
    }
}

