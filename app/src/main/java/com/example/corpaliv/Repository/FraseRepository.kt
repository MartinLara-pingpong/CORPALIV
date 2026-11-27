package com.example.corpaliv.Repository

import com.example.corpaliv.data.FraseApiClient
import com.example.corpaliv.model.FraseResponse

class FraseRepository {

    suspend fun obtenerFrase(): FraseResponse {
        return FraseApiClient.api.obtenerFrase()
    }
}