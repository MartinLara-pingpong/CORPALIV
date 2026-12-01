
package com.example.corpaliv.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object TraduccionApiClient {

    private const val BASE_URL =
        "https://api.mymemory.translated.net/"

    val api: TraduccionApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TraduccionApi::class.java)
    }
}
