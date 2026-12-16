package com.example.corpaliv.model

data class ActualizarPerfilRequest(
    val nombre: String,
    val correo: String,
    val direccion: String,
    val claveActual: String? = null,
    val nuevaClave: String? = null
)

data class CambiarRolRequest(
    val rol: String,
    val activo: Boolean? = null
)

data class SolicitudRecuperacionRequest(
    val correo: String,
    val nombreVerificacion: String
)

data class ConfirmarRecuperacionRequest(
    val correo: String,
    val codigo: String,
    val nuevaClave: String
)

data class MensajeResponse(
    val mensaje: String,
    val expiraEnMinutos: Int? = null
)

data class InvitarCuentaRequest(
    val correo: String,
    val rol: String
)

data class InvitacionResponse(
    val codigo: String,
    val correo: String,
    val nombre: String,
    val rol: String,
    val empresaId: Long? = null,
    val empresaNombre: String? = null,
    val venceEn: String
)

data class AceptarInvitacionRequest(
    val codigo: String,
    val nombre: String,
    val clave: String,
    val direccion: String
)

data class EmpresaRequest(val nombre: String, val correoContacto: String? = null)
data class EmpresaResponse(val id: Long, val nombre: String, val correoContacto: String? = null, val activa: Boolean = true)

data class ActualizarEstadoRequest(
    val estado: String,
    val comentarioGestion: String? = null
)

