package com.example.corpaliv.data.network

object SolicitudService {
    val api: SolicitudApi by lazy {
        ColaboracionApiClient.retrofit.create(SolicitudApi::class.java)
    }
}

