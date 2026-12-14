package com.example.corpaliv.validation

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ResultadoValidacionSolicitud(
    val nombre: String? = null,
    val correo: String? = null,
    val telefono: String? = null,
    val edad: String? = null,
    val fecha: String? = null,
    val motivo: String? = null,
    val aceptaContacto: String? = null
) {
    fun esValido(): Boolean {
        return nombre == null &&
                correo == null &&
                telefono == null &&
                edad == null &&
                fecha == null &&
                motivo == null &&
                aceptaContacto == null
    }
}

object SolicitudValidator {

    const val MOTIVO_MINIMO = 10

    private val validadorCorreo = ValidadorCorreo()

    fun validarMotivo(motivo: String): String? = when {
        motivo.isBlank() -> "Cuéntanos cómo te gustaría colaborar."
        motivo.trim().length < MOTIVO_MINIMO ->
            "El motivo debe tener al menos $MOTIVO_MINIMO caracteres."
        else -> null
    }

    fun validarTelefono(telefono: String, aceptaContacto: Boolean): String? {
        return ValidadorTelefono(obligatorio = aceptaContacto).validar(telefono)
    }

    fun validarFecha(fecha: String): String? = when {
        fecha.isBlank() -> "Selecciona una fecha de disponibilidad."
        !fechaValida(fecha.trim()) -> "La fecha no es válida o ya pasó."
        else -> null
    }

    fun validarEdad(edad: String): String? {
        val edadNumero = edad.trim().toIntOrNull()
        return if (edadNumero == null || edadNumero !in 18..120) {
            "La edad debe estar entre 18 y 120 años."
        } else {
            null
        }
    }

    fun validar(
        nombre: String,
        correo: String,
        edad: String,
        fecha: String,
        motivo: String,
        aceptaContacto: Boolean,
        telefono: String = ""
    ): ResultadoValidacionSolicitud {
        return ResultadoValidacionSolicitud(
            nombre = if (nombre.trim().length < 2) {
                if (nombre.isBlank()) "Introduce tu nombre." else "El nombre debe tener al menos 2 caracteres."
            } else {
                null
            },
            correo = validadorCorreo.validar(correo),
            telefono = validarTelefono(telefono, aceptaContacto),
            edad = validarEdad(edad),
            fecha = validarFecha(fecha),
            motivo = validarMotivo(motivo),
            aceptaContacto = null
        )
    }

    private fun fechaValida(texto: String): Boolean {
        return try {
            val formato = SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("es-CL"))
            formato.isLenient = false
            val fecha = formato.parse(texto) ?: return false
            val hoy = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.time
            !fecha.before(hoy)
        } catch (e: Exception) {
            false
        }
    }
}
