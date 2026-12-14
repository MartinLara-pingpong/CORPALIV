package com.example.corpaliv.data

import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

sealed class ResultadoApi<out T> {
    data class Exito<T>(val datos: T, val desdeCache: Boolean = false) : ResultadoApi<T>()
    data class Error(val mensaje: String, val codigoHttp: Int? = null) : ResultadoApi<Nothing>()
}

/**
 * Clase base abstracta para repositorios conectados a microservicios REST.
 * Estandariza el manejo de respuestas HTTP, códigos de estado y errores de red.
 */
abstract class BaseApiRepository {

    protected suspend fun <T> ejecutarPeticion(
        mensajePorDefecto: String,
        llamada: suspend () -> Response<T>
    ): ResultadoApi<T> {
        return try {
            val respuesta = llamada()
            if (respuesta.isSuccessful) {
                val cuerpo = respuesta.body()
                if (cuerpo != null) {
                    ResultadoApi.Exito(cuerpo)
                } else {
                    ResultadoApi.Error(mensajePorDefecto, respuesta.code())
                }
            } else {
                val errorJson = respuesta.errorBody()?.string()
                val mensaje = extraerMensajeError(errorJson) ?: mensajePorCodigoHttp(
                    codigo = respuesta.code(),
                    porDefecto = mensajePorDefecto
                )
                ResultadoApi.Error(mensaje, respuesta.code())
            }
        } catch (e: IOException) {
            ResultadoApi.Error("No se pudo conectar con el servidor. Verifica tu conexión.")
        } catch (e: Exception) {
            ResultadoApi.Error(e.message?.takeIf { it.isNotBlank() } ?: mensajePorDefecto)
        }
    }

    protected suspend fun ejecutarPeticionSinCuerpo(
        mensajePorDefecto: String,
        llamada: suspend () -> Response<Unit>
    ): ResultadoApi<Unit> {
        return try {
            val respuesta = llamada()
            if (respuesta.isSuccessful) {
                ResultadoApi.Exito(Unit)
            } else {
                val errorJson = respuesta.errorBody()?.string()
                val mensaje = extraerMensajeError(errorJson) ?: mensajePorCodigoHttp(
                    codigo = respuesta.code(),
                    porDefecto = mensajePorDefecto
                )
                ResultadoApi.Error(mensaje, respuesta.code())
            }
        } catch (e: IOException) {
            ResultadoApi.Error("No se pudo conectar con el servidor. Verifica tu conexión.")
        } catch (e: Exception) {
            ResultadoApi.Error(e.message?.takeIf { it.isNotBlank() } ?: mensajePorDefecto)
        }
    }

    protected open fun extraerMensajeError(cuerpoError: String?): String? {
        if (cuerpoError.isNullOrBlank()) return null
        return try {
            JSONObject(cuerpoError).optString("mensaje").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    protected open fun mensajePorCodigoHttp(codigo: Int, porDefecto: String): String {
        return when (codigo) {
            400 -> "Los datos enviados no son válidos."
            401 -> "Sesión no válida o credenciales incorrectas."
            403 -> "No tienes permisos para realizar esta acción."
            404 -> "No se encontró el recurso solicitado."
            409 -> "El registro ya existe en el sistema."
            else -> porDefecto
        }
    }
}

