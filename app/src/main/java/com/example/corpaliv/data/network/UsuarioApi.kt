package com.example.corpaliv.data.network

import com.example.corpaliv.model.*
import retrofit2.Response
import retrofit2.http.*

interface UsuarioApi {

    @POST("api/usuarios/registro")
    suspend fun registrarUsuario(
        @Body solicitud: RegistroRequest
    ): Response<UsuarioResponse>

    @POST("api/usuarios/login")
    suspend fun iniciarSesion(
        @Body solicitud: LoginRequest
    ): Response<UsuarioResponse>

    @POST("api/usuarios/invitaciones")
    suspend fun invitarCuenta(
        @Header("Authorization") bearerToken: String,
        @Body solicitud: InvitarCuentaRequest
    ): Response<InvitacionResponse>

    @POST("api/usuarios/invitaciones/aceptar")
    suspend fun aceptarInvitacion(@Body solicitud: AceptarInvitacionRequest): Response<UsuarioResponse>

    @GET("api/empresas")
    suspend fun listarEmpresas(@Header("Authorization") bearerToken: String): Response<List<EmpresaResponse>>

    @POST("api/empresas")
    suspend fun crearEmpresa(
        @Header("Authorization") bearerToken: String,
        @Body solicitud: EmpresaRequest
    ): Response<EmpresaResponse>

    @GET("api/usuarios")
    suspend fun listarUsuarios(
        @Header("Authorization") bearerToken: String
    ): Response<List<UsuarioResponse>>

    @GET("api/usuarios/perfil")
    suspend fun obtenerMiPerfil(
        @Header("Authorization") bearerToken: String
    ): Response<UsuarioResponse>

    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(
        @Path("id") id: Long,
        @Header("Authorization") bearerToken: String,
        @Body solicitud: ActualizarPerfilRequest
    ): Response<UsuarioResponse>

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Long,
        @Header("Authorization") bearerToken: String,
        @Body solicitud: CambiarRolRequest
    ): Response<UsuarioResponse>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(
        @Path("id") id: Long,
        @Header("Authorization") bearerToken: String
    ): Response<Unit>

    @POST("api/usuarios/recuperacion/solicitar")
    suspend fun solicitarRecuperacion(
        @Body solicitud: SolicitudRecuperacionRequest
    ): Response<MensajeResponse>

    @POST("api/usuarios/recuperacion/confirmar")
    suspend fun confirmarRecuperacion(
        @Body solicitud: ConfirmarRecuperacionRequest
    ): Response<MensajeResponse>
}

