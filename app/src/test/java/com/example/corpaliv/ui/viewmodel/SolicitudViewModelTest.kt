package com.example.corpaliv.ui.viewmodel

import android.app.Application
import com.example.corpaliv.data.ResultadoApi
import com.example.corpaliv.data.SolicitudRepository
import com.example.corpaliv.model.EstadoSolicitud
import com.example.corpaliv.model.SolicitudColaboracion
import com.example.corpaliv.model.TipoColaboracion
import io.mockk.*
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
class SolicitudViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: SolicitudRepository
    private lateinit var viewModel: SolicitudViewModel

    private val solicitud = SolicitudColaboracion(
        id = "sol-1", nombre = "Ana Pérez", correo = "ana@example.cl", edad = 35,
        fechaDisponibilidad = "31/12/2099", motivo = "Quiero colaborar con CORPALIV",
        aceptaContacto = false, disponibilidadRegular = true, recibirNovedades = false
    )

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
        repository = mockk()
        viewModel = SolicitudViewModel(mockk<Application>(relaxed = true), repository, null)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun actualizaCamposYValidaFormularioConLimites() {
        viewModel.actualizarNombre("A")
        viewModel.actualizarCorreo("mal")
        viewModel.actualizarEdad("18a")
        viewModel.actualizarFecha("31/02/2099")
        viewModel.actualizarMotivo("corto")
        viewModel.actualizarAceptaContacto(true)
        assertEquals("", viewModel.formularioState.value.edad)
        assertFalse(viewModel.validarFormulario())
        assertNotNull(viewModel.formularioState.value.errores.nombre)
        assertNotNull(viewModel.formularioState.value.errores.correo)
        assertNotNull(viewModel.formularioState.value.errores.telefono)
        assertNotNull(viewModel.formularioState.value.errores.fecha)

        viewModel.actualizarNombre("Ana Pérez")
        viewModel.actualizarCorreo("ana@example.cl")
        viewModel.actualizarEdad("18")
        viewModel.actualizarFecha("31/12/2099")
        viewModel.actualizarMotivo("Quiero colaborar con CORPALIV")
        viewModel.actualizarTelefono("+56 9 1234 5678")
        viewModel.actualizarTipoColaboracion(TipoColaboracion.DONACION)
        viewModel.actualizarDisponibilidadRegular(true)
        viewModel.actualizarRecibirNovedades(true)
        assertTrue(viewModel.validarFormulario())
        assertEquals(TipoColaboracion.DONACION, viewModel.formularioState.value.tipoColaboracion)
        assertTrue(viewModel.formularioState.value.disponibilidadRegular)
        assertTrue(viewModel.formularioState.value.recibirNovedades)

        viewModel.actualizarAceptaContacto(false)
        assertEquals("", viewModel.formularioState.value.telefono)
        viewModel.limpiarFormulario()
        assertEquals(SolicitudFormularioState(), viewModel.formularioState.value)
    }

    @Test
    fun guardarSolicitudValidaSesionYManejaExitoYError() = runTest(dispatcher) {
        viewModel.guardarSolicitud(solicitud, " ")
        assertFalse(viewModel.uiState.value.enviando)
        assertNotNull(viewModel.uiState.value.error)
        coVerify(exactly = 0) { repository.guardarSolicitud(any(), any()) }

        coEvery { repository.guardarSolicitud(solicitud, "jwt") } returns ResultadoApi.Exito(solicitud)
        viewModel.guardarSolicitud(solicitud, "jwt")
        assertTrue(viewModel.uiState.value.enviando)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.enviando)
        assertEquals(1, viewModel.uiState.value.totalSolicitudes)
        assertEquals(solicitud, viewModel.uiState.value.solicitudes.single())
        assertNotNull(viewModel.uiState.value.mensaje)

        coEvery { repository.guardarSolicitud(solicitud, "jwt") } returns ResultadoApi.Error("Sin permiso", 403)
        viewModel.guardarSolicitud(solicitud, "jwt")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.enviando)
        assertEquals("Sin permiso", viewModel.uiState.value.error)
    }

    @Test
    fun cargaResultadosRemotosCacheadosYError() = runTest(dispatcher) {
        coEvery { repository.obtenerSolicitudes("jwt") } returns
                ResultadoApi.Exito(listOf(solicitud), desdeCache = true)
        viewModel.cargarSolicitudes("jwt")
        assertTrue(viewModel.uiState.value.cargando)
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.totalSolicitudes)
        assertTrue(viewModel.uiState.value.desdeCacheLocal)

        coEvery { repository.obtenerSolicitudesPorCorreo("ana@example.cl", "jwt") } returns
                ResultadoApi.Error("No disponible")
        viewModel.cargarSolicitudesPropias("ana@example.cl", "jwt")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.cargando)
        assertEquals("No disponible", viewModel.uiState.value.error)

        viewModel.limpiarMensajes()
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun actualizarEstadoYEliminarReflejanResultadoEnLaLista() = runTest(dispatcher) {
        coEvery { repository.obtenerSolicitudes("jwt") } returns ResultadoApi.Exito(listOf(solicitud))
        viewModel.cargarSolicitudes("jwt")
        advanceUntilIdle()

        val aprobada = solicitud.copy(estado = EstadoSolicitud.APROBADA.name)
        coEvery {
            repository.actualizarEstado("sol-1", EstadoSolicitud.APROBADA, "Revisada", "jwt")
        } returns ResultadoApi.Exito(aprobada)
        viewModel.actualizarEstadoSolicitud("sol-1", EstadoSolicitud.APROBADA, "Revisada", "jwt")
        advanceUntilIdle()
        assertEquals(EstadoSolicitud.APROBADA.name, viewModel.uiState.value.solicitudes.single().estado)
        assertEquals(1, viewModel.uiState.value.totalSolicitudes)

        coEvery { repository.eliminarSolicitud("sol-1", "jwt") } returns ResultadoApi.Exito(Unit)
        viewModel.eliminarSolicitud("sol-1", "jwt")
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.totalSolicitudes)
        assertTrue(viewModel.uiState.value.solicitudes.isEmpty())
        assertNotNull(viewModel.uiState.value.mensaje)
    }

    @Test
    fun actualizarSolicitudRefrescaListaYConservaDatosAnteError() = runTest(dispatcher) {
        coEvery { repository.obtenerSolicitudes("jwt") } returns ResultadoApi.Exito(listOf(solicitud))
        viewModel.cargarSolicitudes("jwt")
        advanceUntilIdle()

        val actualizada = solicitud.copy(motivo = "Motivo actualizado y válido")
        coEvery { repository.actualizarSolicitud(actualizada, "jwt") } returns ResultadoApi.Exito(actualizada)
        viewModel.actualizarSolicitud(actualizada, "jwt")
        advanceUntilIdle()
        assertEquals("Motivo actualizado y válido", viewModel.uiState.value.solicitudes.single().motivo)
        assertEquals(1, viewModel.uiState.value.totalSolicitudes)

        coEvery { repository.actualizarSolicitud(actualizada, "jwt") } returns ResultadoApi.Error("Sin permiso", 403)
        viewModel.actualizarSolicitud(actualizada, "jwt")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.enviando)
        assertEquals("Sin permiso", viewModel.uiState.value.error)

        coEvery { repository.obtenerSolicitudesPorCorreo("ana@example.cl", "jwt") } returns
                ResultadoApi.Exito(listOf(actualizada), desdeCache = true)
        viewModel.cargarSolicitudesPropias("ana@example.cl", "jwt")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.desdeCacheLocal)
        assertEquals(listOf(actualizada), viewModel.uiState.value.solicitudes)
    }

    @Test
    fun erroresDeEstadoYEliminacionRestablecenIndicadoresDeCarga() = runTest(dispatcher) {
        coEvery { repository.obtenerSolicitudes("jwt") } returns ResultadoApi.Exito(listOf(solicitud))
        viewModel.cargarSolicitudes("jwt")
        advanceUntilIdle()

        coEvery {
            repository.actualizarEstado("sol-1", EstadoSolicitud.RECHAZADA, null, "jwt")
        } returns ResultadoApi.Error("Conflicto", 409)
        viewModel.actualizarEstadoSolicitud("sol-1", EstadoSolicitud.RECHAZADA, null, "jwt")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.enviando)
        assertEquals("Conflicto", viewModel.uiState.value.error)

        coEvery { repository.eliminarSolicitud("sol-1", "jwt") } returns ResultadoApi.Error("Fallo", 500)
        viewModel.eliminarSolicitud("sol-1", "jwt")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.enviando)
        assertEquals("Fallo", viewModel.uiState.value.error)
        assertEquals(listOf(solicitud), viewModel.uiState.value.solicitudes)
    }
}
