package com.example.corpaliv.data

import android.content.Context
import android.graphics.Bitmap
import io.mockk.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

class PerfilFotoStorageTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun guardaFotoDeSolicitudYLimpiaCuandoLaCompresionFalla() {
        val context = mockk<Context>(relaxed = true)
        every { context.filesDir } returns temporaryFolder.root
        val bitmap = mockk<Bitmap>()
        every { bitmap.compress(any(), 90, any<OutputStream>()) } answers {
            thirdArg<OutputStream>().write(byteArrayOf(1, 2, 3))
            true
        }
        val storage = PerfilFotoStorage(context)

        val guardada = storage.guardarFotoSolicitud(bitmap, "sol-1")
        assertEquals("solicitud_sol-1.jpg", guardada)
        assertTrue(File(temporaryFolder.root, guardada!!).exists())

        every { bitmap.compress(any(), 90, any<OutputStream>()) } returns false
        assertNull(storage.guardarFotoSolicitud(bitmap, "sol-2"))
        assertFalse(File(temporaryFolder.root, "solicitud_sol-2.jpg").exists())
    }

    @Test
    fun guardaYEliminaFotoDePerfilYTrataErroresComoFallosControlados() {
        val context = mockk<Context>(relaxed = true)
        every { context.filesDir } returns temporaryFolder.root
        every { context.openFileOutput("foto_perfil.jpg", Context.MODE_PRIVATE) } answers {
            FileOutputStream(File(temporaryFolder.root, "foto_perfil.jpg"))
        }
        val bitmap = mockk<Bitmap>()
        every { bitmap.compress(any(), 90, any<OutputStream>()) } answers {
            thirdArg<OutputStream>().write(byteArrayOf(4, 5, 6))
            true
        }
        val storage = PerfilFotoStorage(context)

        assertTrue(storage.guardarFotoPerfil(bitmap))
        assertTrue(File(temporaryFolder.root, "foto_perfil.jpg").exists())
        assertTrue(storage.eliminarFotoPerfil())
        assertTrue(storage.eliminarFotoPerfil())
        assertNull(storage.cargarFotoSolicitud(""))

        every { context.openFileOutput(any(), any()) } throws SecurityException("sin permiso")
        assertFalse(storage.guardarFotoPerfil(bitmap))
    }
}
