package com.example.corpaliv.Repository

import com.example.corpaliv.data.FraseApi
import com.example.corpaliv.data.FraseApiClient
import com.example.corpaliv.data.TraduccionApi
import com.example.corpaliv.data.TraduccionApiClient
import com.example.corpaliv.model.FraseResponse

class FraseRepository(
    private val fraseApi: FraseApi = FraseApiClient.api,
    private val traduccionApi: TraduccionApi = TraduccionApiClient.api
) {

    suspend fun obtenerFrase(): FraseResponse {
        val fraseOriginal = fraseApi.obtenerFrase()

        val textoTraducido = try {
            val traduccion = traduccionApi.traducir(texto = fraseOriginal.quote)
            traduccion.responseData.translatedText
                .takeIf { it.isNotBlank() }
                ?: fraseOriginal.quote
        } catch (_: Exception) {
            fraseOriginal.quote
        }

        return fraseOriginal.copy(quote = textoTraducido)
    }
}
