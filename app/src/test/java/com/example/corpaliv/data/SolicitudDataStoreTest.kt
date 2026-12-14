package com.example.corpaliv.data

import android.content.Context
import com.example.corpaliv.model.SolicitudColaboracion
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SolicitudDataStoreTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    private fun contextoTemporal(): Context = mockk<Context>(relaxed = true).also { context ->
        every { context.applicationContext } returns context
        every { context.filesDir } returns temporaryFolder.newFolder()
    }

    private fun solicitud(id: String, correo: String = "ana@example.cl", motivo: String = "Motivo de apoyo") =
        SolicitudColaboracion(
            id = id, nombre = "Ana Pérez", correo = correo, edad = 32,
            fechaDisponibilidad = "31/12/2099", motivo = motivo,
            aceptaContacto = true, disponibilidadRegular = false, recibirNovedades = true,
            rutaFotografia = "foto-$id.jpg", telefono = "+56912345678",
            propietarioCorreo = correo, estado = "EN_REVISION", tipoColaboracion = "DONACION",
            comentarioGestion = "En evaluación"
        )

    @Test
    fun almacenaFiltraActualizaYEliminaSolicitudes() = runTest {
        val store = SolicitudDataStore(contextoTemporal())
        assertTrue(store.obtenerSolicitudes().isEmpty())

        store.guardarSolicitud(solicitud("1"))
        store.guardarSolicitud(solicitud("1", motivo = "Versión nueva"))
        store.guardarSolicitud(solicitud("2", correo = "otra@example.cl"))
        assertEquals(2, store.obtenerSolicitudes().size)
        assertEquals("Versión nueva", store.obtenerSolicitudes().first().motivo)
        assertEquals(1, store.obtenerSolicitudesPorCorreo(" ANA@EXAMPLE.CL ").size)
        assertTrue(store.obtenerSolicitudesPorCorreo(" ").isEmpty())

        val modificada = solicitud("1", motivo = "Actualizada")
        assertTrue(store.actualizarSolicitud(modificada))
        assertEquals("Actualizada", store.obtenerSolicitudes().first().motivo)
        assertFalse(store.actualizarSolicitud(solicitud("no-existe")))

        assertTrue(store.eliminarSolicitud("2"))
        assertFalse(store.eliminarSolicitud("no-existe"))
        assertEquals(listOf("1"), store.obtenerSolicitudes().map { it.id })

        store.reemplazarSolicitudes(listOf(solicitud("3")))
        assertEquals(listOf("3"), store.obtenerSolicitudes().map { it.id })
        store.limpiar()
        assertTrue(store.obtenerSolicitudes().isEmpty())
    }
}
