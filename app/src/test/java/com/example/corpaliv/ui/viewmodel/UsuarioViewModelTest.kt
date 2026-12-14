package com.example.corpaliv.ui.viewmodel

import android.app.Application
import com.example.corpaliv.data.ResultadoApi
import com.example.corpaliv.data.SesionLocalStorage
import com.example.corpaliv.data.UsuarioGuardado
import com.example.corpaliv.data.UsuarioRepository
import com.example.corpaliv.model.RolUsuario
import com.example.corpaliv.model.UsuarioResponse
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
class UsuarioViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: UsuarioRepository
    private lateinit var session: SesionLocalStorage
    private lateinit var viewModel: UsuarioViewModel

    private val usuario = UsuarioResponse(
        id = 7, nombre = "Ana Pérez", correo = "ana@example.cl", direccion = "Av. Norte 10",
        rol = "DONANTE", token = "jwt"
    )

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
        repository = mockk()
        session = mockk(relaxed = true)
        viewModel = UsuarioViewModel(mockk<Application>(relaxed = true), repository, session, null)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun actualizacionesLimpianErroresYRegistroImpideRolPrivilegiado() {
        viewModel.actualizarNombre("A")
        viewModel.actualizarCorreo("mal")
        viewModel.actualizarClave("123")
        viewModel.actualizarDireccion("x")
        assertFalse(viewModel.validarFormulario())
        assertNotNull(viewModel.errores.value.nombre)
        assertNotNull(viewModel.errores.value.correo)
        assertNotNull(viewModel.errores.value.clave)
        assertNotNull(viewModel.errores.value.direccion)

        viewModel.actualizarNombre("Ana Pérez")
        viewModel.actualizarCorreo("ana@example.cl")
        viewModel.actualizarClave("Clave123")
        viewModel.actualizarDireccion("Av. Norte 10")
        viewModel.actualizarRolRegistro(RolUsuario.ADMIN)
        assertEquals(RolUsuario.DONANTE, viewModel.uiState.value.rolSeleccionado)
        viewModel.actualizarRolRegistro(RolUsuario.ENCARGADO_EMPRESA)
        assertEquals(RolUsuario.DONANTE, viewModel.uiState.value.rolSeleccionado)
        assertTrue(viewModel.validarFormulario())
    }

    @Test
    fun loginInvalidoExitosoErrorYExcepcionActualizanEstados() = runTest(dispatcher) {
        var resultado: Boolean? = null
        viewModel.iniciarSesion("incorrecto", "1") { resultado = it }
        assertEquals(false, resultado)
        assertNotNull(viewModel.loginErrores.value.correo)
        coVerify(exactly = 0) { repository.validarCredenciales(any(), any()) }

        coEvery { repository.validarCredenciales("ana@example.cl", "Clave123") } returns
                ResultadoApi.Exito(usuario)
        viewModel.iniciarSesion("ana@example.cl", "Clave123") { resultado = it }
        assertTrue(viewModel.authEstado.value.cargando)
        advanceUntilIdle()
        assertEquals(true, resultado)
        assertEquals("jwt", viewModel.usuarioActual.value?.token)
        assertNotNull(viewModel.authEstado.value.mensajeExito)
        coVerify { session.guardarSesion(match { it.correo == "ana@example.cl" && it.token == "jwt" }) }

        coEvery { repository.validarCredenciales("ana@example.cl", "Errada1") } returns
                ResultadoApi.Error("Credenciales incorrectas", 401)
        viewModel.iniciarSesion("ana@example.cl", "Errada1") { resultado = it }
        advanceUntilIdle()
        assertEquals(false, resultado)
        assertEquals("Credenciales incorrectas", viewModel.authEstado.value.errorGeneral)

        coEvery { repository.validarCredenciales("ana@example.cl", "Falla123") } throws
                IllegalStateException("backend")
        viewModel.iniciarSesion("ana@example.cl", "Falla123") { resultado = it }
        advanceUntilIdle()
        assertEquals(false, resultado)
        assertEquals("No se pudo conectar con el servidor.", viewModel.authEstado.value.errorGeneral)
        assertFalse(viewModel.authEstado.value.cargando)
    }

    @Test
    fun perfilMantieneTokenLocalYGestionaValidacionYError() = runTest(dispatcher) {
        coEvery { repository.validarCredenciales("ana@example.cl", "Clave123") } returns
                ResultadoApi.Exito(usuario)
        viewModel.iniciarSesion("ana@example.cl", "Clave123") {}
        advanceUntilIdle()

        viewModel.actualizarPerfil("A", "mal", "x")
        assertFalse(viewModel.perfilEstado.value.cargando)
        assertNotNull(viewModel.perfilEstado.value.errorGeneral)
        assertNotNull(viewModel.perfilEstado.value.errores.correo)

        coEvery {
            repository.actualizarPerfil(7, "jwt", "Ana Pérez", "ana@example.cl", "Av. Centro 4", "", "")
        } returns ResultadoApi.Exito(usuario.copy(nombre = "Ana Pérez", direccion = "Av. Centro 4", token = null))
        viewModel.actualizarPerfil("Ana Pérez", "ana@example.cl", "Av. Centro 4")
        assertTrue(viewModel.perfilEstado.value.cargando)
        advanceUntilIdle()
        assertEquals("jwt", viewModel.usuarioActual.value?.token)
        assertNotNull(viewModel.perfilEstado.value.mensajeExito)
        viewModel.limpiarMensajePerfil()
        assertNull(viewModel.perfilEstado.value.mensajeExito)

        coEvery {
            repository.actualizarPerfil(7, "jwt", "Ana Pérez", "ana@example.cl", "Av. Centro 4", "", "")
        } returns ResultadoApi.Error("No autorizado", 403)
        viewModel.actualizarPerfil("Ana Pérez", "ana@example.cl", "Av. Centro 4")
        advanceUntilIdle()
        assertEquals("No autorizado", viewModel.perfilEstado.value.errorGeneral)
    }

    @Test
    fun recuperacionValidaEnvioConfirmacionYLimitesDeCodigo() = runTest(dispatcher) {
        viewModel.actualizarCorreoRecuperacion("mala")
        viewModel.actualizarNombreVerificacion(" ")
        viewModel.solicitarCodigoRecuperacion()
        assertNotNull(viewModel.recuperacionEstado.value.errores.correo)
        assertNotNull(viewModel.recuperacionEstado.value.errores.nombreVerificacion)

        viewModel.actualizarCorreoRecuperacion("ana@example.cl")
        viewModel.actualizarNombreVerificacion("Ana Pérez")
        coEvery { repository.solicitarRecuperacion("ana@example.cl", "Ana Pérez") } returns
                ResultadoApi.Exito(com.example.corpaliv.model.MensajeResponse("Revisa tu correo"))
        viewModel.solicitarCodigoRecuperacion()
        assertTrue(viewModel.recuperacionEstado.value.cargando)
        advanceUntilIdle()
        assertTrue(viewModel.recuperacionEstado.value.pasoCodigoEnviado)
        assertFalse(viewModel.recuperacionEstado.value.cargando)

        viewModel.actualizarCodigoRecuperacion("1234567")
        assertEquals("", viewModel.recuperacionEstado.value.codigo)
        viewModel.actualizarCodigoRecuperacion("123456")
        viewModel.actualizarNuevaClaveRecuperacion("Clave123")
        coEvery { repository.confirmarRecuperacion("ana@example.cl", "123456", "Clave123") } returns
                ResultadoApi.Exito(com.example.corpaliv.model.MensajeResponse("Clave cambiada"))
        viewModel.confirmarRecuperacion()
        advanceUntilIdle()
        assertTrue(viewModel.recuperacionEstado.value.recuperacionCompletada)
        viewModel.reiniciarRecuperacion()
        assertFalse(viewModel.recuperacionEstado.value.recuperacionCompletada)
    }

    @Test
    fun cerrarSesionLimpiaEstadoYAdminRestringeGestionDeUsuarios() = runTest(dispatcher) {
        coEvery { repository.validarCredenciales("ana@example.cl", "Clave123") } returns
                ResultadoApi.Exito(usuario)
        viewModel.iniciarSesion("ana@example.cl", "Clave123") {}
        advanceUntilIdle()
        viewModel.cargarUsuariosAdmin()
        assertEquals("Solo un administrador puede ver los usuarios.", viewModel.adminEstado.value.error)
        coVerify(exactly = 0) { repository.listarUsuarios(any()) }

        viewModel.cerrarSesion()
        advanceUntilIdle()
        assertNull(viewModel.usuarioActual.value)
        assertNull(viewModel.adminEstado.value.error)
        coVerify { session.cerrarSesion() }
    }

    @Test
    fun registroGuardaSesionYRepresentaErrorDelRepositorio() = runTest(dispatcher) {
        viewModel.actualizarNombre("Ana Pérez")
        viewModel.actualizarCorreo("ana@example.cl")
        viewModel.actualizarClave("Clave123")
        viewModel.actualizarDireccion("Av. Norte 10")
        coEvery {
            repository.registrarCuenta("Ana Pérez", "ana@example.cl", "Av. Norte 10", "Clave123", RolUsuario.DONANTE)
        } returns ResultadoApi.Exito(usuario)

        var resultado: Boolean? = null
        viewModel.registrarCuenta { resultado = it }
        assertTrue(viewModel.authEstado.value.cargando)
        advanceUntilIdle()
        assertEquals(true, resultado)
        assertEquals("ana@example.cl", viewModel.usuarioActual.value?.correo)
        assertNotNull(viewModel.authEstado.value.mensajeExito)
        assertEquals("", viewModel.uiState.value.nombre)

        viewModel.actualizarNombre("Ana Pérez")
        viewModel.actualizarCorreo("ana@example.cl")
        viewModel.actualizarClave("Clave123")
        viewModel.actualizarDireccion("Av. Norte 10")
        coEvery {
            repository.registrarCuenta("Ana Pérez", "ana@example.cl", "Av. Norte 10", "Clave123", RolUsuario.DONANTE)
        } returns ResultadoApi.Error("Correo ya existe", 409)
        viewModel.registrarCuenta { resultado = it }
        advanceUntilIdle()
        assertEquals(false, resultado)
        assertEquals("Correo ya existe", viewModel.authEstado.value.errorGeneral)
        assertEquals("Correo ya existe", viewModel.errores.value.correo)
    }

    @Test
    fun cargaSesionGuardadaYCapturaErrorDeAlmacenamientoInicial() = runTest(dispatcher) {
        val sessionWithData = mockk<SesionLocalStorage>()
        coEvery { sessionWithData.obtenerSesion() } returns UsuarioGuardado(
            id = 9, nombre = "Ana Pérez", correo = "ana@example.cl", token = "local-jwt"
        )
        val loaded = UsuarioViewModel(mockk<Application>(relaxed = true), repository, sessionWithData, null)
        advanceUntilIdle()
        assertEquals("local-jwt", loaded.usuarioActual.value?.token)

        val sessionWithError = mockk<SesionLocalStorage>()
        coEvery { sessionWithError.obtenerSesion() } throws IllegalStateException("storage")
        val another = UsuarioViewModel(mockk<Application>(relaxed = true), repository, sessionWithError, null)
        advanceUntilIdle()
        assertNull(another.usuarioActual.value)
    }

    @Test
    fun administracionSoloOperaComoAdminYActualizaListaEnExito() = runTest(dispatcher) {
        val admin = usuario.copy(rol = RolUsuario.ADMIN.name, token = "admin-jwt")
        coEvery { repository.validarCredenciales("ana@example.cl", "Clave123") } returns ResultadoApi.Exito(admin)
        viewModel.iniciarSesion("ana@example.cl", "Clave123") {}
        advanceUntilIdle()

        coEvery { repository.listarUsuarios("admin-jwt") } returns ResultadoApi.Exito(listOf(usuario))
        coEvery { repository.listarEmpresas("admin-jwt") } returns ResultadoApi.Error("sin empresas")
        viewModel.cargarUsuariosAdmin()
        assertTrue(viewModel.adminEstado.value.cargando)
        advanceUntilIdle()
        assertEquals(listOf(usuario), viewModel.adminEstado.value.usuarios)

        val coordinador = usuario.copy(rol = RolUsuario.COORDINADOR.name)
        coEvery { repository.cambiarRol(7, "admin-jwt", RolUsuario.COORDINADOR, true) } returns
                ResultadoApi.Exito(coordinador)
        viewModel.cambiarRolUsuario(7, RolUsuario.COORDINADOR, true)
        advanceUntilIdle()
        assertEquals(RolUsuario.COORDINADOR.name, viewModel.adminEstado.value.usuarios.single().rol)
        assertNotNull(viewModel.adminEstado.value.mensaje)

        coEvery { repository.eliminarUsuario(7, "admin-jwt") } returns ResultadoApi.Exito(Unit)
        viewModel.eliminarUsuarioAdmin(7)
        advanceUntilIdle()
        assertTrue(viewModel.adminEstado.value.usuarios.isEmpty())
        assertNotNull(viewModel.adminEstado.value.mensaje)
    }

    @Test
    fun recuperacionRepresentaErrorDeEnvioYConfirmacion() = runTest(dispatcher) {
        viewModel.actualizarCorreoRecuperacion("ana@example.cl")
        viewModel.actualizarNombreVerificacion("Ana Pérez")
        coEvery { repository.solicitarRecuperacion(any(), any()) } returns ResultadoApi.Error("No encontrado", 404)
        viewModel.solicitarCodigoRecuperacion()
        advanceUntilIdle()
        assertFalse(viewModel.recuperacionEstado.value.cargando)
        assertEquals("No encontrado", viewModel.recuperacionEstado.value.errorGeneral)

        viewModel.actualizarCodigoRecuperacion("123456")
        viewModel.actualizarNuevaClaveRecuperacion("Clave123")
        coEvery { repository.confirmarRecuperacion(any(), any(), any()) } returns
                ResultadoApi.Error("Código expirado", 400)
        viewModel.confirmarRecuperacion()
        advanceUntilIdle()
        assertFalse(viewModel.recuperacionEstado.value.recuperacionCompletada)
        assertEquals("Código expirado", viewModel.recuperacionEstado.value.errorGeneral)
    }
}
