
package com.example.corpaliv.data.network

import com.example.corpaliv.model.SolicitudColaboracion
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SolicitudApi {

    @POST("api/solicitudes")
    suspend fun guardarSolicitud(
        @Body solicitud: SolicitudColaboracion
    ): Response<SolicitudColaboracion>

    @GET("api/solicitudes")
    suspend fun listarSolicitudes(): Response<List<SolicitudColaboracion>>

    @GET("api/solicitudes/{id}")
    suspend fun buscarPorId(
        @Path("id") id: String
    ): Response<SolicitudColaboracion>

    @GET("api/solicitudes/propietario/{correo}")
    suspend fun listarPorPropietario(
        @Path("correo") correo: String
    ): Response<List<SolicitudColaboracion>>

    @PUT("api/solicitudes/{id}")
    suspend fun actualizarSolicitud(
        @Path("id") id: String,
        @Body solicitud: SolicitudColaboracion
    ): Response<SolicitudColaboracion>

    @DELETE("api/solicitudes/{id}")
    suspend fun eliminarSolicitud(
        @Path("id") id: String
    ): Response<Unit>
}
