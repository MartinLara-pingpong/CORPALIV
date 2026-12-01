package com.example.corpaliv.ui.viewmodel

import com.example.corpaliv.Repository.FraseRepository
import com.example.corpaliv.model.FraseResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FraseViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FraseRepository
    private lateinit var viewModel: FraseViewModel

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
        repository = mockk()
        viewModel = FraseViewModel(repository)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargarFrase_exito_actualizaEstado() = runTest(dispatcher) {
        val respuesta = FraseResponse(
            id = 1,
            quote = "Sigue adelante",
            author = "Autor"
        )

        coEvery { repository.obtenerFrase() } returns respuesta

        viewModel.cargarFrase()
        advanceUntilIdle()

        assertEquals(respuesta, viewModel.frase)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.error)
    }

    @Test
    fun cargarFrase_error_actualizaEstado() = runTest(dispatcher) {
        coEvery { repository.obtenerFrase() } throws RuntimeException("Error de conexión")

        viewModel.cargarFrase()
        advanceUntilIdle()

        assertNull(viewModel.frase)
        assertFalse(viewModel.cargando)
        assertEquals("No se pudo cargar la frase.", viewModel.error)
    }
}
