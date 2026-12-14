package com.example.corpaliv.data

import com.example.corpaliv.data.network.SolicitudApi
import com.example.corpaliv.data.network.SolicitudService
import com.example.corpaliv.model.ActualizarEstadoRequest
import com.example.corpaliv.model.EstadoSolicitud
import com.example.corpaliv.model.SolicitudColaboracion

class SolicitudRepository(
    private val api: SolicitudApi = SolicitudService.api,
    private val localCache: SolicitudesLocalCache? = null
) : BaseApiRepository() {

    suspend fun asignarEmpresa(id: String, empresaId: Long, token: String): ResultadoApi<SolicitudColaboracion> =
        ejecutarPeticion("No se pudo asignar la empresa.") { api.asignarEmpresa(bearer(token), id, empresaId) }

    suspend fun registrarGestionEmpresa(id: String, nota: String, token: String): ResultadoApi<SolicitudColaboracion> =
        ejecutarPeticion("No se pudo registrar el contacto.") { api.registrarGestionEmpresa(bearer(token), id, nota) }

    suspend fun guardarSolicitud(
        solicitud: SolicitudColaboracion,
        token: String
    ): ResultadoApi<SolicitudColaboracion> {
        val resultado = ejecutarPeticion("Error al guardar la solicitud.") {
            api.guardarSolicitud(bearer(token), solicitud)
        }
        if (resultado is ResultadoApi.Exito) {
            localCache?.guardarSolicitud(resultado.datos)
        }
        return resultado
    }

    suspend fun obtenerSolicitudes(token: String): ResultadoApi<List<SolicitudColaboracion>> {
        val resultado = ejecutarPeticion("Error al listar las solicitudes.") {
            api.listarSolicitudes(bearer(token))
        }
        if (resultado is ResultadoApi.Exito) {
            localCache?.reemplazarSolicitudes(resultado.datos)
            return resultado
        }
        if (resultado is ResultadoApi.Error && resultado.codigoHttp == null) {
            val locales = localCache?.obtenerSolicitudes().orEmpty()
            if (locales.isNotEmpty()) {
                return ResultadoApi.Exito(locales, desdeCache = true)
            }
        }
        return resultado
    }

    suspend fun obtenerSolicitudesPorCorreo(
        correo: String,
        token: String
    ): ResultadoApi<List<SolicitudColaboracion>> {
        val resultado = ejecutarPeticion("Error al buscar tus solicitudes.") {
            api.listarPorPropietario(bearer(token), correo.trim().lowercase())
        }
        if (resultado is ResultadoApi.Exito) {
            resultado.datos.forEach { localCache?.guardarSolicitud(it) }
            return resultado
        }
        if (resultado is ResultadoApi.Error && resultado.codigoHttp == null) {
            val locales = localCache?.obtenerSolicitudesPorCorreo(correo).orEmpty()
            if (locales.isNotEmpty()) {
                return ResultadoApi.Exito(locales, desdeCache = true)
            }
        }
        return resultado
    }

    suspend fun actualizarSolicitud(
        solicitud: SolicitudColaboracion,
        token: String
    ): ResultadoApi<SolicitudColaboracion> {
        val resultado = ejecutarPeticion("No se pudo actualizar la solicitud.") {
            api.actualizarSolicitud(bearer(token), solicitud.id, solicitud)
        }
        if (resultado is ResultadoApi.Exito) {
            localCache?.actualizarSolicitud(resultado.datos)
        }
        return resultado
    }

    suspend fun actualizarEstado(
        id: String,
        estado: EstadoSolicitud,
        comentarioGestion: String?,
        token: String
    ): ResultadoApi<SolicitudColaboracion> {
        val resultado = ejecutarPeticion("No se pudo actualizar el estado de la solicitud.") {
            api.actualizarEstado(
                bearerToken = bearer(token),
                id = id,
                solicitud = ActualizarEstadoRequest(
                    estado = estado.name,
                    comentarioGestion = comentarioGestion?.trim()
                )
            )
        }
        if (resultado is ResultadoApi.Exito) {
            localCache?.actualizarSolicitud(resultado.datos)
        }
        return resultado
    }

    suspend fun eliminarSolicitud(id: String, token: String): ResultadoApi<Unit> {
        val resultado = ejecutarPeticionSinCuerpo("No se pudo eliminar la solicitud.") {
            api.eliminarSolicitud(bearer(token), id)
        }
        if (resultado is ResultadoApi.Exito) {
            localCache?.eliminarSolicitud(id)
        }
        return resultado
    }

    suspend fun obtenerCacheLocalPorCorreo(correo: String): List<SolicitudColaboracion> {
        return localCache?.obtenerSolicitudesPorCorreo(correo).orEmpty()
    }

    private fun bearer(token: String): String = "Bearer $token"
}
