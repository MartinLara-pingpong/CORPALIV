package com.example.corpaliv.repository

import com.example.corpaliv.data.ResultadoApi
import com.example.corpaliv.data.UsuarioRepository
import com.example.corpaliv.data.network.UsuarioApi
import com.example.corpaliv.model.*
import io.mockk.*
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class UsuarioRepositoryTest {
    private lateinit var api: UsuarioApi
    private lateinit var repository: UsuarioRepository

    private val usuario = UsuarioResponse(7, "Ana Pérez", "ana@example.cl", "Av. Norte 10", token = "jwt")

    @Before
    fun preparar() {
        api = mockk()
        repository = UsuarioRepository(api)
    }

    @Test
    fun registrarCuentaNormalizaDatosYDevuelveUsuario() = runTest {
        val solicitud = slot<RegistroRequest>()
        coEvery { api.registrarUsuario(capture(solicitud)) } returns Response.success(usuario)

        val resultado = repository.registrarCuenta(
            nombre = " Ana Pérez ", correo = " ANA@EXAMPLE.CL ", direccion = " Av. Norte 10 ",
            clave = "Clave123", rol = RolUsuario.ENCARGADO_EMPRESA
        )

        assertEquals(ResultadoApi.Exito(usuario), resultado)
        assertEquals("Ana Pérez", solicitud.captured.nombre)
        assertEquals("ana@example.cl", solicitud.captured.correo)
        assertEquals("Av. Norte 10", solicitud.captured.direccion)
        assertEquals("DONANTE", solicitud.captured.rol)
    }

    @Test
    fun loginYPerfilAgreganBearerYNormalizanCampos() = runTest {
        val login = slot<LoginRequest>()
        coEvery { api.iniciarSesion(capture(login)) } returns Response.success(usuario)
        assertEquals(ResultadoApi.Exito(usuario), repository.validarCredenciales(" ANA@EXAMPLE.CL ", "Clave123"))
        assertEquals("ana@example.cl", login.captured.correo)

        val perfil = slot<ActualizarPerfilRequest>()
        coEvery { api.actualizarPerfil(7, "Bearer jwt", capture(perfil)) } returns Response.success(usuario)
        repository.actualizarPerfil(7, "jwt", " Ana ", " ANA@EXAMPLE.CL ", " Av. Norte ", " ", " ")
        assertEquals("ana@example.cl", perfil.captured.correo)
        assertNull(perfil.captured.claveActual)
        assertNull(perfil.captured.nuevaClave)
    }

    @Test
    fun accionesAdministrativasYRecuperacionEnvianTokenYDatosEsperados() = runTest {
        coEvery { api.listarUsuarios("Bearer admin") } returns Response.success(listOf(usuario))
        assertEquals(listOf(usuario), (repository.listarUsuarios("admin") as ResultadoApi.Exito).datos)

        val rol = slot<CambiarRolRequest>()
        coEvery { api.cambiarRol(7, "Bearer admin", capture(rol)) } returns Response.success(usuario)
        repository.cambiarRol(7, "admin", RolUsuario.COORDINADOR, activo = false)
        assertEquals("COORDINADOR", rol.captured.rol)
        assertEquals(false, rol.captured.activo)

        val solicitudRecuperacion = slot<SolicitudRecuperacionRequest>()
        coEvery { api.solicitarRecuperacion(capture(solicitudRecuperacion)) } returns
                Response.success(MensajeResponse("Si existe la cuenta, recibirá instrucciones."))
        repository.solicitarRecuperacion(" ANA@EXAMPLE.CL ", " Ana Pérez ")
        assertEquals("ana@example.cl", solicitudRecuperacion.captured.correo)
        assertEquals("Ana Pérez", solicitudRecuperacion.captured.nombreVerificacion)

        val confirmacion = slot<ConfirmarRecuperacionRequest>()
        coEvery { api.confirmarRecuperacion(capture(confirmacion)) } returns
                Response.success(MensajeResponse("Contraseña actualizada."))
        repository.confirmarRecuperacion(" ANA@EXAMPLE.CL ", " 123456 ", "Nueva123")
        assertEquals("123456", confirmacion.captured.codigo)
        assertEquals("Nueva123", confirmacion.captured.nuevaClave)
    }

    @Test
    fun traduceHttpYErroresDeRedYSinCuerpo() = runTest {
        coEvery { api.listarUsuarios(any()) } returns Response.error(401, ResponseBody.create(null, ""))
        val noAutorizado = repository.listarUsuarios("expirado") as ResultadoApi.Error
        assertEquals(401, noAutorizado.codigoHttp)
        assertTrue(noAutorizado.mensaje.contains("Sesi"))

        coEvery { api.listarUsuarios(any()) } throws IOException("offline")
        val sinRed = repository.listarUsuarios("token") as ResultadoApi.Error
        assertNull(sinRed.codigoHttp)
        assertTrue(sinRed.mensaje.contains("conectar"))

        coEvery { api.eliminarUsuario(7, "Bearer jwt") } returns Response.success(Unit)
        assertTrue(repository.eliminarUsuario(7, "jwt") is ResultadoApi.Exito)
    }
}
