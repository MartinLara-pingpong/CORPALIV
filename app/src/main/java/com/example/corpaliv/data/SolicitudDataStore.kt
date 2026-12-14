package com.example.corpaliv.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.corpaliv.model.EstadoSolicitud
import com.example.corpaliv.model.SolicitudColaboracion
import com.example.corpaliv.model.TipoColaboracion
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.solicitudesDataStore by preferencesDataStore(
    name = "corpaliv_solicitudes"
)

interface SolicitudesLocalCache {
    suspend fun reemplazarSolicitudes(solicitudes: List<SolicitudColaboracion>)
    suspend fun guardarSolicitud(solicitud: SolicitudColaboracion)
    suspend fun obtenerSolicitudes(): List<SolicitudColaboracion>
    suspend fun obtenerSolicitudesPorCorreo(correo: String): List<SolicitudColaboracion>
    suspend fun actualizarSolicitud(solicitudActualizada: SolicitudColaboracion): Boolean
    suspend fun eliminarSolicitud(id: String): Boolean
    suspend fun limpiar()
}

class SolicitudDataStore(
    private val context: Context
) : SolicitudesLocalCache {

    private val solicitudesKey =
        stringPreferencesKey("solicitudes_colaboracion")

    override suspend fun reemplazarSolicitudes(solicitudes: List<SolicitudColaboracion>) {
        context.solicitudesDataStore.edit { preferencias ->
            val arreglo = JSONArray()
            solicitudes.forEach { arreglo.put(solicitudAJson(it)) }
            preferencias[solicitudesKey] = arreglo.toString()
        }
    }

    override suspend fun guardarSolicitud(solicitud: SolicitudColaboracion) {
        context.solicitudesDataStore.edit { preferencias ->
            val actuales = preferencias[solicitudesKey]?.let { JSONArray(it) } ?: JSONArray()
            val nuevas = JSONArray()
            var reemplazada = false
            for (i in 0 until actuales.length()) {
                val elemento = actuales.getJSONObject(i)
                if (elemento.optString("id") == solicitud.id) {
                    nuevas.put(solicitudAJson(solicitud))
                    reemplazada = true
                } else {
                    nuevas.put(elemento)
                }
            }
            if (!reemplazada) {
                nuevas.put(solicitudAJson(solicitud))
            }
            preferencias[solicitudesKey] = nuevas.toString()
        }
    }

    override suspend fun obtenerSolicitudes(): List<SolicitudColaboracion> {
        val preferencias = context.solicitudesDataStore.data.first()
        val contenido = preferencias[solicitudesKey] ?: return emptyList()
        return jsonALista(JSONArray(contenido))
    }

    override suspend fun obtenerSolicitudesPorCorreo(correo: String): List<SolicitudColaboracion> {
        val correoNormalizado = correo.trim().lowercase()
        if (correoNormalizado.isBlank()) return emptyList()
        return obtenerSolicitudes().filter {
            it.propietarioCorreo.trim().lowercase() == correoNormalizado
        }
    }

    override suspend fun eliminarSolicitud(id: String): Boolean {
        var eliminada = false

        context.solicitudesDataStore.edit { preferencias ->
            val contenido = preferencias[solicitudesKey] ?: return@edit
            val actuales = JSONArray(contenido)
            val actualizadas = JSONArray()

            for (i in 0 until actuales.length()) {
                val elemento = actuales.getJSONObject(i)
                if (elemento.optString("id") == id) {
                    eliminada = true
                } else {
                    actualizadas.put(elemento)
                }
            }

            preferencias[solicitudesKey] = actualizadas.toString()
        }

        return eliminada
    }

    override suspend fun actualizarSolicitud(solicitudActualizada: SolicitudColaboracion): Boolean {
        var actualizada = false

        context.solicitudesDataStore.edit { preferencias ->
            val contenido = preferencias[solicitudesKey] ?: return@edit
            val actuales = JSONArray(contenido)
            val nuevas = JSONArray()

            for (i in 0 until actuales.length()) {
                val elemento = actuales.getJSONObject(i)
                if (elemento.optString("id") == solicitudActualizada.id) {
                    nuevas.put(solicitudAJson(solicitudActualizada))
                    actualizada = true
                } else {
                    nuevas.put(elemento)
                }
            }

            if (actualizada) {
                preferencias[solicitudesKey] = nuevas.toString()
            }
        }

        return actualizada
    }

    override suspend fun limpiar() {
        context.solicitudesDataStore.edit { preferencias ->
            preferencias.remove(solicitudesKey)
        }
    }

    private fun solicitudAJson(solicitud: SolicitudColaboracion) = JSONObject().apply {
        put("id", solicitud.id)
        put("nombre", solicitud.nombre)
        put("correo", solicitud.correo)
        put("telefono", solicitud.telefono)
        put("edad", solicitud.edad)
        put("fechaDisponibilidad", solicitud.fechaDisponibilidad)
        put("motivo", solicitud.motivo)
        put("aceptaContacto", solicitud.aceptaContacto)
        put("disponibilidadRegular", solicitud.disponibilidadRegular)
        put("recibirNovedades", solicitud.recibirNovedades)
        put("rutaFotografia", solicitud.rutaFotografia)
        put("propietarioCorreo", solicitud.propietarioCorreo)
        put("estado", solicitud.estado)
        put("tipoColaboracion", solicitud.tipoColaboracion)
        put("comentarioGestion", solicitud.comentarioGestion)
    }

    private fun jsonALista(json: JSONArray): List<SolicitudColaboracion> {
        return List(json.length()) { indice ->
            val elemento = json.getJSONObject(indice)
            SolicitudColaboracion(
                id = elemento.getString("id"),
                nombre = elemento.getString("nombre"),
                correo = elemento.getString("correo"),
                telefono = elemento.optString("telefono", ""),
                edad = elemento.getInt("edad"),
                fechaDisponibilidad = elemento.getString("fechaDisponibilidad"),
                motivo = elemento.getString("motivo"),
                aceptaContacto = elemento.getBoolean("aceptaContacto"),
                disponibilidadRegular = elemento.getBoolean("disponibilidadRegular"),
                recibirNovedades = elemento.getBoolean("recibirNovedades"),
                rutaFotografia = elemento.optString("rutaFotografia", "")
                    .takeIf { it.isNotBlank() && it != "null" },
                propietarioCorreo = elemento.optString("propietarioCorreo", ""),
                estado = elemento.optString("estado", EstadoSolicitud.PENDIENTE.name),
                tipoColaboracion = elemento.optString("tipoColaboracion", TipoColaboracion.VOLUNTARIADO.name),
                comentarioGestion = elemento.optString("comentarioGestion", "")
                    .takeIf { it.isNotBlank() && it != "null" }
            )
        }
    }
}
