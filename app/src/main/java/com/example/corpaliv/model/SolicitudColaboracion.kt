package com.example.corpaliv.model

data class SolicitudColaboracion(
    val id: String,
    override val nombre: String,
    override val correo: String,
    val edad: Int,
    val fechaDisponibilidad: String,
    val motivo: String,
    val aceptaContacto: Boolean,
    val disponibilidadRegular: Boolean,
    val recibirNovedades: Boolean,
    val rutaFotografia: String? = null,
    val telefono: String = "",
    val propietarioCorreo: String = "",
    val estado: String = EstadoSolicitud.PENDIENTE.name,
    val tipoColaboracion: String = TipoColaboracion.VOLUNTARIADO.name,
    val comentarioGestion: String? = null,
    val empresaAsignadaId: Long? = null,
    val gestionEmpresa: String? = null
) : ParticipanteCorpaliv() {

    fun obtenerEstadoEnum(): EstadoSolicitud = EstadoSolicitud.desdeTexto(estado)

    fun obtenerTipoEnum(): TipoColaboracion = TipoColaboracion.desdeTexto(tipoColaboracion)

    override fun resumenParticipacion(): String {
        return "$nombre · ${obtenerTipoEnum().etiqueta} (${obtenerEstadoEnum().etiqueta})"
    }
}
