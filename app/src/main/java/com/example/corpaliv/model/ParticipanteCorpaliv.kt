package com.example.corpaliv.model

enum class RolUsuario(
    val etiqueta: String,
    val descripcion: String
) {
    DONANTE(
        etiqueta = "Donante / Colaborador",
        descripcion = "Crea colaboraciones y revisa el estado de sus propios aportes."
    ),
    ENCARGADO_EMPRESA(
        etiqueta = "Encargado de empresa",
        descripcion = "Revisa colaboraciones asignadas a su empresa y contacta a donantes que lo autorizaron."
    ),
    COORDINADOR(
        etiqueta = "Coordinador CORPALIV",
        descripcion = "Revisa, evalúa y actualiza el estado de las solicitudes recibidas."
    ),
    ADMIN(
        etiqueta = "Administrador",
        descripcion = "Control total de cuentas, roles y gestión de colaboraciones."
    );

    fun puedeGestionarSolicitudes(): Boolean = this == COORDINADOR || this == ADMIN

    fun puedeAdministrarUsuarios(): Boolean = this == ADMIN

    fun esRolPublico(): Boolean = this == DONANTE

    companion object {
        fun desdeTexto(valor: String?): RolUsuario {
            if (valor.isNullOrBlank()) return DONANTE
            if (valor.equals("VOLUNTARIO", true) || valor.equals("ALIADO", true)) return DONANTE
            return entries.firstOrNull {
                it.name.equals(valor.trim(), ignoreCase = true)
            } ?: DONANTE
        }
    }
}

enum class EstadoSolicitud(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    EN_REVISION("En revisión"),
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada");

    companion object {
        fun desdeTexto(valor: String?): EstadoSolicitud {
            if (valor.isNullOrBlank()) return PENDIENTE
            return entries.firstOrNull {
                it.name.equals(valor.trim(), ignoreCase = true)
            } ?: PENDIENTE
        }
    }
}

enum class TipoColaboracion(val etiqueta: String) {
    VOLUNTARIADO("Voluntariado"),
    ALIANZA_EMPRESARIAL("Alianza empresarial"),
    DONACION("Donación / Aporte");

    companion object {
        fun desdeTexto(valor: String?): TipoColaboracion {
            if (valor.isNullOrBlank()) return VOLUNTARIADO
            return entries.firstOrNull {
                it.name.equals(valor.trim(), ignoreCase = true)
            } ?: VOLUNTARIADO
        }
    }
}

/**
 * Clase base abstracta para representar participantes dentro del ecosistema CORPALIV.
 * Permite herencia y polimorfismo entre perfiles de usuario y solicitudes de colaboración.
 */
abstract class ParticipanteCorpaliv {
    abstract val nombre: String
    abstract val correo: String

    abstract fun resumenParticipacion(): String

    open fun iniciales(): String {
        val partes = nombre.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (partes.isEmpty()) return "C"
        return partes.take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
    }
}

