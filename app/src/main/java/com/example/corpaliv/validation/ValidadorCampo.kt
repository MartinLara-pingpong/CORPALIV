package com.example.corpaliv.validation

/**
 * Contrato genérico de validación reutilizable para formularios de CORPALIV.
 */
interface ValidadorCampo<T> {
    fun validar(valor: T): String?
}

/**
 * Clase base abstracta para validadores de texto.
 * Centraliza la verificación de campo obligatorio y longitud mínima,
 * delegando la validación de formato específico a cada subclase (polimorfismo).
 */
abstract class ValidadorTextoBase(
    private val mensajeRequerido: String,
    private val longitudMinima: Int = 1,
    private val mensajeLongitud: String? = null
) : ValidadorCampo<String> {

    final override fun validar(valor: String): String? {
        val limpio = valor.trim()
        if (limpio.isEmpty()) {
            return mensajeRequerido
        }
        if (limpio.length < longitudMinima) {
            return mensajeLongitud ?: mensajeRequerido
        }
        return validarFormato(limpio)
    }

    protected open fun validarFormato(textoLimpio: String): String? = null
}

class ValidadorNombre : ValidadorTextoBase(
    mensajeRequerido = "Introduce tu nombre completo.",
    longitudMinima = 3,
    mensajeLongitud = "El nombre debe tener al menos 3 caracteres."
)

class ValidadorCorreo : ValidadorTextoBase(
    mensajeRequerido = "Introduce un correo electrónico válido."
) {
    override fun validarFormato(textoLimpio: String): String? {
        return if (REGEX_CORREO.matches(textoLimpio)) {
            null
        } else {
            "Introduce un correo electrónico válido."
        }
    }

    companion object {
        private val REGEX_CORREO =
            Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}

class ValidadorClave(
    private val exigirComplejidad: Boolean = true
) : ValidadorTextoBase(
    mensajeRequerido = "La contraseña es obligatoria.",
    longitudMinima = 6,
    mensajeLongitud = "La contraseña debe tener al menos 6 caracteres."
) {
    override fun validarFormato(textoLimpio: String): String? {
        if (!exigirComplejidad) return null
        val tieneLetra = textoLimpio.any { it.isLetter() }
        val tieneNumero = textoLimpio.any { it.isDigit() }
        return if (tieneLetra && tieneNumero) {
            null
        } else {
            "La contraseña debe incluir al menos una letra y un número."
        }
    }
}

class ValidadorDireccion : ValidadorTextoBase(
    mensajeRequerido = "Introduce tu dirección.",
    longitudMinima = 5,
    mensajeLongitud = "La dirección debe tener al menos 5 caracteres."
)

class ValidadorTelefono(
    private val obligatorio: Boolean
) : ValidadorCampo<String> {
    override fun validar(valor: String): String? {
        if (!obligatorio) return null
        val limpio = valor.trim()
        if (limpio.isEmpty()) return "Introduce tu número de teléfono."
        val digitos = limpio.filter { it.isDigit() }
        return if (digitos.length < 8) {
            "Introduce un número de teléfono válido (mínimo 8 dígitos)."
        } else {
            null
        }
    }
}

class ValidadorCodigoRecuperacion : ValidadorTextoBase(
    mensajeRequerido = "Ingresa el código de recuperación.",
    longitudMinima = 6,
    mensajeLongitud = "El código debe tener 6 dígitos."
) {
    override fun validarFormato(textoLimpio: String): String? {
        return if (textoLimpio.length == 6 && textoLimpio.all { it.isDigit() }) {
            null
        } else {
            "El código debe tener exactamente 6 dígitos numéricos."
        }
    }
}

