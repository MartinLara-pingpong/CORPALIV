
package com.example.corpaliv.data

import com.example.corpaliv.data.network.SolicitudService
import com.example.corpaliv.model.SolicitudColaboracion

class SolicitudRepository {

    private val api = SolicitudService.api

    suspend fun guardarSolicitud(
        solicitud: SolicitudColaboracion
    ) {
        val respuesta = api.guardarSolicitud(solicitud)

        if (!respuesta.isSuccessful) {
            throw Exception("Error al guardar: ${respuesta.code()}")
        }
    }

    suspend fun obtenerSolicitudes(): List<SolicitudColaboracion> {
        val respuesta = api.listarSolicitudes()

        if (!respuesta.isSuccessful) {
            throw Exception("Error al listar: ${respuesta.code()}")
        }

        return respuesta.body() ?: emptyList()
    }

    suspend fun obtenerSolicitudesPorCorreo(
        correo: String
    ): List<SolicitudColaboracion> {
        val respuesta = api.listarPorPropietario(correo)

        if (!respuesta.isSuccessful) {
            throw Exception("Error al buscar solicitudes: ${respuesta.code()}")
        }

        return respuesta.body() ?: emptyList()
    }

    suspend fun eliminarSolicitud(id: String): Boolean {
        val respuesta = api.eliminarSolicitud(id)
        return respuesta.isSuccessful
    }

    suspend fun eliminarSolicitudPropia(
        id: String,
        correoPropietario: String
    ): Boolean {
        val propias = obtenerSolicitudesPorCorreo(correoPropietario)

        if (propias.none { it.id == id }) {
            return false
        }

        return eliminarSolicitud(id)
    }

    suspend fun actualizarSolicitud(
        solicitud: SolicitudColaboracion
    ): Boolean {
        val respuesta = api.actualizarSolicitud(
            id = solicitud.id,
            solicitud = solicitud
        )

        return respuesta.isSuccessful
    }
}
