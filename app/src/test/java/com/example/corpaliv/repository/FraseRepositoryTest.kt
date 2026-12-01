package com.example.corpaliv.Repository

import com.example.corpaliv.data.FraseApi
import com.example.corpaliv.data.TraduccionApi
import com.example.corpaliv.model.FraseResponse
import com.example.corpaliv.model.TraduccionResponse
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FraseRepositoryTest {

    private lateinit var fraseApi: FraseApi
    private lateinit var traduccionApi: TraduccionApi
    private lateinit var repository: FraseRepository

    @Before
    fun preparar() {
        fraseApi = mockk()
        traduccionApi = mockk()

        repository = FraseRepository(
            fraseApi = fraseApi,
            traduccionApi = traduccionApi
        )
    }

    @Test
    fun obtenerFrase_traduceCorrectamente() = runTest {

        val fraseOriginal = FraseResponse(
            id = 1,
            quote = "Never give up",
            author = "Autor"
        )

        val traduccion = mockk<TraduccionResponse>()

        every {
            traduccion.responseData.translatedText
        } returns "Nunca te rindas"

        coEvery {
            fraseApi.obtenerFrase()
        } returns fraseOriginal

        coEvery {
            traduccionApi.traducir(texto = "Never give up")
        } returns traduccion

        val resultado = repository.obtenerFrase()

        assertEquals("Nunca te rindas", resultado.quote)
        assertEquals("Autor", resultado.author)
        assertEquals(1, resultado.id)
    }

    @Test
    fun obtenerFrase_fallaCuandoNoPuedeObtenerLaFrase() = runTest {

        coEvery {
            fraseApi.obtenerFrase()
        } throws RuntimeException("Error de conexión")

        try {
            repository.obtenerFrase()
            throw AssertionError("Se esperaba una excepción")
        } catch (e: RuntimeException) {
            assertEquals("Error de conexión", e.message)
        }
    }
}