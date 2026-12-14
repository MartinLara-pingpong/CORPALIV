package com.example.corpaliv.data

import com.example.corpaliv.data.network.UsuarioApi
import com.example.corpaliv.data.network.UsuarioService
import com.example.corpaliv.model.*

class UsuarioRepository(
    private val api: UsuarioApi = UsuarioService.api
) : BaseApiRepository() {

    suspend fun invitarCuenta(token: String, solicitud: InvitarCuentaRequest): ResultadoApi<InvitacionResponse> =
        ejecutarPeticion("No se pudo crear la invitación.") {
            api.invitarCuenta(bearer(token), solicitud)
        }

    suspend fun aceptarInvitacion(solicitud: AceptarInvitacionRequest): ResultadoApi<UsuarioResponse> =
        ejecutarPeticion("No se pudo validar la invitación.") { api.aceptarInvitacion(solicitud) }

    suspend fun listarEmpresas(token: String): ResultadoApi<List<EmpresaResponse>> =
        ejecutarPeticion("No se pudieron cargar las empresas.") { api.listarEmpresas(bearer(token)) }

    suspend fun crearEmpresa(token: String, solicitud: EmpresaRequest): ResultadoApi<EmpresaResponse> =
        ejecutarPeticion("No se pudo crear la empresa.") { api.crearEmpresa(bearer(token), solicitud) }

    suspend fun registrarCuenta(
        nombre: String,
        correo: String,
        direccion: String,
        clave: String,
        rol: RolUsuario = RolUsuario.DONANTE
    ): ResultadoApi<UsuarioResponse> {
        val solicitud = RegistroRequest(
            nombre = nombre.trim(),
            correo = correo.trim().lowercase(),
            direccion = direccion.trim(),
            clave = clave,
            rol = RolUsuario.DONANTE.name
        )
        return ejecutarPeticion("No se pudo completar el registro.") {
            api.registrarUsuario(solicitud)
        }
    }

    suspend fun validarCredenciales(
        correo: String,
        clave: String
    ): ResultadoApi<UsuarioResponse> {
        val solicitud = LoginRequest(
            correo = correo.trim().lowercase(),
            clave = clave
        )
        return ejecutarPeticion("Correo o contraseña incorrectos.") {
            api.iniciarSesion(solicitud)
        }
    }

    suspend fun actualizarPerfil(
        id: Long,
        token: String,
        nombre: String,
        correo: String,
        direccion: String,
        claveActual: String? = null,
        nuevaClave: String? = null
    ): ResultadoApi<UsuarioResponse> {
        val request = ActualizarPerfilRequest(
            nombre = nombre.trim(),
            correo = correo.trim().lowercase(),
            direccion = direccion.trim(),
            claveActual = claveActual?.takeIf { it.isNotBlank() },
            nuevaClave = nuevaClave?.takeIf { it.isNotBlank() }
        )
        return ejecutarPeticion("No se pudo actualizar el perfil.") {
            api.actualizarPerfil(id, bearer(token), request)
        }
    }

    suspend fun listarUsuarios(token: String): ResultadoApi<List<UsuarioResponse>> {
        return ejecutarPeticion("No se pudieron cargar los usuarios.") {
            api.listarUsuarios(bearer(token))
        }
    }

    suspend fun cambiarRol(
        id: Long,
        token: String,
        nuevoRol: RolUsuario,
        activo: Boolean?
    ): ResultadoApi<UsuarioResponse> {
        return ejecutarPeticion("No se pudo actualizar el rol del usuario.") {
            api.cambiarRol(
                id = id,
                bearerToken = bearer(token),
                solicitud = CambiarRolRequest(rol = nuevoRol.name, activo = activo)
            )
        }
    }

    suspend fun eliminarUsuario(id: Long, token: String): ResultadoApi<Unit> {
        return ejecutarPeticionSinCuerpo("No se pudo eliminar el usuario.") {
            api.eliminarUsuario(id, bearer(token))
        }
    }

    suspend fun solicitarRecuperacion(
        correo: String,
        nombreVerificacion: String
    ): ResultadoApi<MensajeResponse> {
        return ejecutarPeticion("No se pudo iniciar la recuperación de contraseña.") {
            api.solicitarRecuperacion(
                SolicitudRecuperacionRequest(
                    correo = correo.trim().lowercase(),
                    nombreVerificacion = nombreVerificacion.trim()
                )
            )
        }
    }

    suspend fun confirmarRecuperacion(
        correo: String,
        codigo: String,
        nuevaClave: String
    ): ResultadoApi<MensajeResponse> {
        return ejecutarPeticion("No se pudo restablecer la contraseña.") {
            api.confirmarRecuperacion(
                ConfirmarRecuperacionRequest(
                    correo = correo.trim().lowercase(),
                    codigo = codigo.trim(),
                    nuevaClave = nuevaClave
                )
            )
        }
    }

    private fun bearer(token: String): String = "Bearer $token"
}
