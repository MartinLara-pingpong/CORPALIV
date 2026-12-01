
package com.example.corpaliv.data

import com.example.corpaliv.model.FraseResponse
import retrofit2.http.GET

interface FraseApi {

    @GET("quotes/random")
    suspend fun obtenerFrase(): FraseResponse
}
