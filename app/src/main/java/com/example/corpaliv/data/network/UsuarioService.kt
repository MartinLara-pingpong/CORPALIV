package com.example.corpaliv.data.network

object UsuarioService {
    val api: UsuarioApi by lazy {
        ApiClient.retrofit.create(UsuarioApi::class.java)
    }
}

