package com.example.corpaliv.data

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UsuarioDataStoreTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test
    fun sesionSeNormalizaPersisteYSeElimina() = runTest {
        val context = mockk<Context>(relaxed = true)
        every { context.applicationContext } returns context
        every { context.filesDir } returns temporaryFolder.newFolder()
        val store = UsuarioDataStore(context)

        assertNull(store.obtenerSesion())
        store.guardarSesion(
            UsuarioGuardado(
                id = 14, nombre = "  Ana Pérez ", correo = " ANA@EXAMPLE.CL ",
                direccion = " Av. Norte ", rol = com.example.corpaliv.model.RolUsuario.ADMIN,
                activo = false, token = "jwt"
            )
        )

        val saved = store.obtenerSesion()
        assertEquals(14L, saved?.id)
        assertEquals("Ana Pérez", saved?.nombre)
        assertEquals("ana@example.cl", saved?.correo)
        assertEquals("Av. Norte", saved?.direccion)
        assertEquals(com.example.corpaliv.model.RolUsuario.ADMIN, saved?.rol)
        assertFalse(saved?.activo ?: true)
        assertEquals("jwt", saved?.token)

        store.cerrarSesion()
        assertNull(store.obtenerSesion())
    }
}
