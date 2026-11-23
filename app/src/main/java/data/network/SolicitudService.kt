package com.example.corpaliv.data.network

object SolicitudService {
    val api: SolicitudApi =
        ColaboracionApiClient.retrofit.create(SolicitudApi::class.java)
}