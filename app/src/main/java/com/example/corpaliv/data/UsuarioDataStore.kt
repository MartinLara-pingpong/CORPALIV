package com.example.corpaliv.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.corpaliv.model.ParticipanteCorpaliv
import com.example.corpaliv.model.RolUsuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.usuarioDataStore by preferencesDataStore(
    name = "corpaliv_usuario"
)

data class UsuarioGuardado(
    val id: Long = 0L,
    override val nombre: String = "",
    override val correo: String = "",
    val direccion: String = "",
    val rol: RolUsuario = RolUsuario.DONANTE,
    val activo: Boolean = true,
    val token: String = "",
    val empresaId: Long? = null,
    val empresaNombre: String? = null
) : ParticipanteCorpaliv() {

    override fun resumenParticipacion(): String {
        return "$nombre · ${rol.etiqueta}"
    }
}

interface SesionLocalStorage {
    val usuario: Flow<UsuarioGuardado?>
    suspend fun guardarSesion(usuario: UsuarioGuardado)
    suspend fun obtenerSesion(): UsuarioGuardado?
    suspend fun cerrarSesion()
}

class UsuarioDataStore(
    private val context: Context
) : SesionLocalStorage {

    private object Keys {
        val ID = longPreferencesKey("usuario_id")
        val NOMBRE = stringPreferencesKey("nombre")
        val CORREO = stringPreferencesKey("correo")
        val DIRECCION = stringPreferencesKey("direccion")
        val ROL = stringPreferencesKey("rol")
        val ACTIVO = booleanPreferencesKey("activo")
        val TOKEN = stringPreferencesKey("token")
        val EMPRESA_ID = longPreferencesKey("empresa_id")
        val EMPRESA_NOMBRE = stringPreferencesKey("empresa_nombre")
    }

    override val usuario: Flow<UsuarioGuardado?> =
        context.usuarioDataStore.data.map { preferencias ->
            val correo = preferencias[Keys.CORREO].orEmpty()
            val token = preferencias[Keys.TOKEN].orEmpty()
            if (correo.isBlank() || token.isBlank()) {
                null
            } else {
                UsuarioGuardado(
                    id = preferencias[Keys.ID] ?: 0L,
                    nombre = preferencias[Keys.NOMBRE].orEmpty(),
                    correo = correo,
                    direccion = preferencias[Keys.DIRECCION].orEmpty(),
                    rol = RolUsuario.desdeTexto(preferencias[Keys.ROL]),
                    activo = preferencias[Keys.ACTIVO] ?: true,
                    token = token,
                    empresaId = preferencias[Keys.EMPRESA_ID],
                    empresaNombre = preferencias[Keys.EMPRESA_NOMBRE]
                )
            }
        }

    override suspend fun guardarSesion(usuario: UsuarioGuardado) {
        context.usuarioDataStore.edit { preferencias ->
            preferencias[Keys.ID] = usuario.id
            preferencias[Keys.NOMBRE] = usuario.nombre.trim()
            preferencias[Keys.CORREO] = usuario.correo.trim().lowercase()
            preferencias[Keys.DIRECCION] = usuario.direccion.trim()
            preferencias[Keys.ROL] = usuario.rol.name
            preferencias[Keys.ACTIVO] = usuario.activo
            preferencias[Keys.TOKEN] = usuario.token
            usuario.empresaId?.let { preferencias[Keys.EMPRESA_ID] = it } ?: preferencias.remove(Keys.EMPRESA_ID)
            usuario.empresaNombre?.let { preferencias[Keys.EMPRESA_NOMBRE] = it } ?: preferencias.remove(Keys.EMPRESA_NOMBRE)
        }
    }

    override suspend fun obtenerSesion(): UsuarioGuardado? {
        return usuario.first()
    }

    override suspend fun cerrarSesion() {
        context.usuarioDataStore.edit { preferencias ->
            preferencias.clear()
        }
    }
}
