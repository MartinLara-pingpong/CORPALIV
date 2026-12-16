package com.example.corpaliv.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ColaboracionApiClient {

    private const val BASE_URL = "http://10.0.2.2:8090/"

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}

