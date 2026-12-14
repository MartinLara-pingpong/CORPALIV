package com.example.corpaliv.data.network

import com.example.corpaliv.model.ActualizarEstadoRequest
import com.example.corpaliv.model.SolicitudColaboracion
import retrofit2.Response
import retrofit2.http.*

interface SolicitudApi {

    @POST("api/solicitudes")
    suspend fun guardarSolicitud(
        @Header("Authorization") bearerToken: String,
        @Body solicitud: SolicitudColaboracion
    ): Response<SolicitudColaboracion>

    @GET("api/solicitudes")
    suspend fun listarSolicitudes(
        @Header("Authorization") bearerToken: String
    ): Response<List<SolicitudColaboracion>>

    @GET("api/solicitudes/{id}")
    suspend fun buscarPorId(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String
    ): Response<SolicitudColaboracion>

    @GET("api/solicitudes/propietario/{correo}")
    suspend fun listarPorPropietario(
        @Header("Authorization") bearerToken: String,
        @Path("correo") correo: String
    ): Response<List<SolicitudColaboracion>>

    @PUT("api/solicitudes/{id}")
    suspend fun actualizarSolicitud(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String,
        @Body solicitud: SolicitudColaboracion
    ): Response<SolicitudColaboracion>

    @PATCH("api/solicitudes/{id}/estado")
    suspend fun actualizarEstado(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String,
        @Body solicitud: ActualizarEstadoRequest
    ): Response<SolicitudColaboracion>

    @PATCH("api/solicitudes/{id}/empresa/{empresaId}")
    suspend fun asignarEmpresa(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String,
        @Path("empresaId") empresaId: Long
    ): Response<SolicitudColaboracion>

    @PATCH("api/solicitudes/{id}/gestion-empresa")
    suspend fun registrarGestionEmpresa(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String,
        @Body nota: String
    ): Response<SolicitudColaboracion>

    @DELETE("api/solicitudes/{id}")
    suspend fun eliminarSolicitud(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: String
    ): Response<Unit>
}

