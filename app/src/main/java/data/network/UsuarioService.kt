
package com.example.corpaliv.data.network

object UsuarioService {

    val api: UsuarioApi = ApiClient.retrofit.create(UsuarioApi::class.java)

}
