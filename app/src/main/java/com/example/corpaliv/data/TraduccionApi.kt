
package com.example.corpaliv.data

import com.example.corpaliv.model.TraduccionResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TraduccionApi {

    @GET("get")
    suspend fun traducir(
        @Query("q") texto: String,
        @Query("langpair") idiomas: String = "en|es"
    ): TraduccionResponse
}
