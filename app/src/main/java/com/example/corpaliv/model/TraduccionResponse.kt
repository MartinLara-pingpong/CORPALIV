
package com.example.corpaliv.model

data class TraduccionResponse(
    val responseData: TraduccionData
)

data class TraduccionData(
    val translatedText: String
)
