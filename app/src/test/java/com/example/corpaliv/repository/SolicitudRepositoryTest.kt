package com.example.corpaliv.repository

import com.example.corpaliv.data.ResultadoApi
import com.example.corpaliv.data.SolicitudRepository
import com.example.corpaliv.data.SolicitudesLocalCache
import com.example.corpaliv.data.network.SolicitudApi
import com.example.corpaliv.model.*
import io.mockk.*
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class SolicitudRepositoryTest {
    private lateinit var api: SolicitudApi
    private lateinit var cache: SolicitudesLocalCache
    private lateinit var repository: SolicitudRepository

    private val solicitud = SolicitudColaboracion(
        id = "sol-1", nombre = "Ana Pérez", correo = "ana@example.cl", edad = 35,
        fechaDisponibilidad = "31/12/2099", motivo = "Quiero colaborar con el equipo",
        aceptaContacto = true, disponibilidadRegular = false, recibirNovedades = true,
        propietarioCorreo = "ana@example.cl"
    )

    @Before
    fun preparar() {
        api = mockk()
        cache = mockk(relaxed = true)
        repository = SolicitudRepository(api, cache)
    }

    @Test
    fun listarActualizaCacheYEnCaidaDeRedDevuelveCacheMarcada() = runTest {
        coEvery { api.listarSolicitudes("Bearer jwt") } returns Response.success(listOf(solicitud))
        coEvery { cache.reemplazarSolicitudes(listOf(solicitud)) } just Runs
        val remoto = repository.obtenerSolicitudes("jwt") as ResultadoApi.Exito
        assertEquals(listOf(solicitud), remoto.datos)
        assertFalse(remoto.desdeCache)

        coEvery { api.listarSolicitudes("Bearer jwt") } throws IOException("offline")
        coEvery { cache.obtenerSolicitudes() } returns listOf(solicitud)
        val local = repository.obtenerSolicitudes("jwt") as ResultadoApi.Exito
        assertEquals(listOf(solicitud), local.datos)
        assertTrue(local.desdeCache)
    }

    @Test
    fun listarPorPropietarioNormalizaCorreoYGuardaResultados() = runTest {
        coEvery { api.listarPorPropietario("Bearer jwt", "ana@example.cl") } returns
                Response.success(listOf(solicitud))
        val resultado = repository.obtenerSolicitudesPorCorreo(" ANA@EXAMPLE.CL ", "jwt")
        assertEquals(listOf(solicitud), (resultado as ResultadoApi.Exito).datos)
        coVerify(exactly = 1) { cache.guardarSolicitud(solicitud) }
    }

    @Test
    fun guardarActualizarEstadoYEliminarPersistenCambiosEnCache() = runTest {
        coEvery { api.guardarSolicitud("Bearer jwt", solicitud) } returns Response.success(solicitud)
        assertTrue(repository.guardarSolicitud(solicitud, "jwt") is ResultadoApi.Exito)
        coVerify { cache.guardarSolicitud(solicitud) }

        coEvery { api.actualizarSolicitud("Bearer jwt", "sol-1", solicitud) } returns Response.success(solicitud)
        assertTrue(repository.actualizarSolicitud(solicitud, "jwt") is ResultadoApi.Exito)
        coVerify { cache.actualizarSolicitud(solicitud) }

        val estado = slot<ActualizarEstadoRequest>()
        coEvery {
            api.actualizarEstado("Bearer jwt", "sol-1", capture(estado))
        } returns Response.success(solicitud.copy(estado = EstadoSolicitud.APROBADA.name))
        assertTrue(
            repository.actualizarEstado("sol-1", EstadoSolicitud.APROBADA, " listo ", "jwt")
                    is ResultadoApi.Exito
        )
        assertEquals("APROBADA", estado.captured.estado)
        assertEquals("listo", estado.captured.comentarioGestion)

        coEvery { api.eliminarSolicitud("Bearer jwt", "sol-1") } returns Response.success(Unit)
        assertTrue(repository.eliminarSolicitud("sol-1", "jwt") is ResultadoApi.Exito)
        coVerify { cache.eliminarSolicitud("sol-1") }
    }

    @Test
    fun cacheVaciaNoOcultaErroresHttpNiSePresentaComoResultadoRemoto() = runTest {
        coEvery { api.listarSolicitudes(any()) } throws IOException("sin conexión")
        coEvery { cache.obtenerSolicitudes() } returns emptyList()
        assertTrue(repository.obtenerSolicitudes("jwt") is ResultadoApi.Error)

        coEvery { api.listarSolicitudes(any()) } returns Response.error(403, ResponseBody.create(null, ""))
        val forbidden = repository.obtenerSolicitudes("jwt") as ResultadoApi.Error
        coVerify(exactly = 1) { cache.obtenerSolicitudes() }
        assertEquals(403, forbidden.codigoHttp)
        assertTrue(forbidden.mensaje.contains("permisos"))
    }
}
