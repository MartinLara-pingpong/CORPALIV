
package com.example.corpaliv.data

import com.example.corpaliv.data.network.UsuarioService
import com.example.corpaliv.model.LoginRequest
import com.example.corpaliv.model.RegistroRequest
import com.example.corpaliv.model.UsuarioResponse

class UsuarioRepository {

    suspend fun registrarCuenta(
        nombre: String,
        correo: String,
        direccion: String,
        clave: String
    ): UsuarioResponse? {
        return try {
            val solicitud = RegistroRequest(
                nombre = nombre,
                correo = correo,
                direccion = direccion,
                clave = clave
            )

            val respuesta = UsuarioService.api.registrarUsuario(solicitud)

            if (respuesta.isSuccessful) respuesta.body() else null
        } catch (e: Exception) {
            null
        }
    }

    suspend fun validarCredenciales(
        correo: String,
        clave: String
    ): UsuarioResponse? {
        return try {
            val solicitud = LoginRequest(
                correo = correo,
                clave = clave
            )

            val respuesta = UsuarioService.api.iniciarSesion(solicitud)

            if (respuesta.isSuccessful) respuesta.body() else null
        } catch (e: Exception) {
            null
        }
    }
}
