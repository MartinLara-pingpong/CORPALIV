
package com.example.corpaliv.data.network

import com.example.corpaliv.model.UsuarioResponse
import com.example.corpaliv.model.RegistroRequest
import com.example.corpaliv.model.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.List

interface UsuarioApi {

    @POST("api/usuarios/registro")
    suspend fun registrarUsuario(
        @Body solicitud: RegistroRequest
    ): Response<UsuarioResponse>

    @POST("api/usuarios/login")
    suspend fun iniciarSesion(
        @Body solicitud: LoginRequest
    ): Response<UsuarioResponse>

    @GET("api/usuarios")
    suspend fun listarUsuarios(): Response<List<UsuarioResponse>>
}
