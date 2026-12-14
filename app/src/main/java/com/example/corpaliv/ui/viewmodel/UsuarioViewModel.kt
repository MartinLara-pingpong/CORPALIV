package com.example.corpaliv.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.AlmacenamientoFotos
import com.example.corpaliv.data.PerfilFotoStorage
import com.example.corpaliv.data.ResultadoApi
import com.example.corpaliv.data.SesionLocalStorage
import com.example.corpaliv.data.UsuarioDataStore
import com.example.corpaliv.data.UsuarioGuardado
import com.example.corpaliv.data.UsuarioRepository
import com.example.corpaliv.model.RolUsuario
import com.example.corpaliv.model.AceptarInvitacionRequest
import com.example.corpaliv.model.EmpresaResponse
import com.example.corpaliv.model.InvitarCuentaRequest
import com.example.corpaliv.model.InvitacionResponse
import com.example.corpaliv.model.UsuarioErrores
import com.example.corpaliv.model.UsuarioResponse
import com.example.corpaliv.model.UsuarioUiState
import com.example.corpaliv.validation.LoginErrores
import com.example.corpaliv.validation.PerfilErrores
import com.example.corpaliv.validation.RecuperacionErrores
import com.example.corpaliv.validation.UsuarioValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AuthEstadoUi(
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val mensajeExito: String? = null
)

data class PerfilEstadoUi(
    val cargando: Boolean = false,
    val errores: PerfilErrores = PerfilErrores(),
    val mensajeExito: String? = null,
    val errorGeneral: String? = null
)

data class RecuperacionEstadoUi(
    val pasoCodigoEnviado: Boolean = false,
    val cargando: Boolean = false,
    val correo: String = "",
    val nombreVerificacion: String = "",
    val codigo: String = "",
    val nuevaClave: String = "",
    val errores: RecuperacionErrores = RecuperacionErrores(),
    val mensaje: String? = null,
    val errorGeneral: String? = null,
    val recuperacionCompletada: Boolean = false
)

data class AdminUsuariosUiState(
    val cargando: Boolean = false,
    val usuarios: List<UsuarioResponse> = emptyList(),
    val empresas: List<EmpresaResponse> = emptyList(),
    val invitacion: InvitacionResponse? = null,
    val mensaje: String? = null,
    val error: String? = null
)

class UsuarioViewModel(
    application: Application,
    private val usuarioRepository: UsuarioRepository,
    private val sesionStorage: SesionLocalStorage?,
    private val fotoStorage: AlmacenamientoFotos?
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        usuarioRepository = UsuarioRepository(),
        sesionStorage = UsuarioDataStore(application.applicationContext),
        fotoStorage = PerfilFotoStorage(application.applicationContext)
    )

    private val _uiState = MutableStateFlow(UsuarioUiState())
    val uiState: StateFlow<UsuarioUiState> = _uiState.asStateFlow()

    private val _errores = MutableStateFlow(UsuarioErrores())
    val errores: StateFlow<UsuarioErrores> = _errores.asStateFlow()

    private val _loginErrores = MutableStateFlow(LoginErrores())
    val loginErrores: StateFlow<LoginErrores> = _loginErrores.asStateFlow()

    private val _authEstado = MutableStateFlow(AuthEstadoUi())
    val authEstado: StateFlow<AuthEstadoUi> = _authEstado.asStateFlow()

    private val _usuarioActual = MutableStateFlow<UsuarioGuardado?>(null)
    val usuarioActual: StateFlow<UsuarioGuardado?> = _usuarioActual.asStateFlow()

    private val _perfilEstado = MutableStateFlow(PerfilEstadoUi())
    val perfilEstado: StateFlow<PerfilEstadoUi> = _perfilEstado.asStateFlow()

    private val _recuperacionEstado = MutableStateFlow(RecuperacionEstadoUi())
    val recuperacionEstado: StateFlow<RecuperacionEstadoUi> = _recuperacionEstado.asStateFlow()

    private val _adminEstado = MutableStateFlow(AdminUsuariosUiState())
    val adminEstado: StateFlow<AdminUsuariosUiState> = _adminEstado.asStateFlow()

    private val _fotoPerfil = MutableStateFlow<Bitmap?>(null)
    val fotoPerfil: StateFlow<Bitmap?> = _fotoPerfil.asStateFlow()

    init {
        cargarSesionGuardada()
    }

    private fun cargarSesionGuardada() {
        val storage = sesionStorage ?: return
        viewModelScope.launch {
            try {
                val guardada = storage.obtenerSesion()
                if (guardada != null && _usuarioActual.value == null) {
                    _usuarioActual.value = guardada
                }
            } catch (_: Exception) {
                // Ignora errores de lectura inicial de preferencia.
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
        _authEstado.value = AuthEstadoUi()
        _perfilEstado.value = PerfilEstadoUi()
        _adminEstado.value = AdminUsuariosUiState()
        viewModelScope.launch {
            sesionStorage?.cerrarSesion()
        }
    }

    fun actualizarNombre(nombre: String) {
        _uiState.update { it.copy(nombre = nombre) }
        _errores.update { it.copy(nombre = null) }
        limpiarMensajesAuth()
    }

    fun actualizarCorreo(correo: String) {
        _uiState.update { it.copy(correo = correo) }
        _errores.update { it.copy(correo = null) }
        limpiarMensajesAuth()
    }

    fun actualizarClave(clave: String) {
        _uiState.update { it.copy(clave = clave) }
        _errores.update { it.copy(clave = null) }
        limpiarMensajesAuth()
    }

    fun actualizarDireccion(direccion: String) {
        _uiState.update { it.copy(direccion = direccion) }
        _errores.update { it.copy(direccion = null) }
        limpiarMensajesAuth()
    }

    fun actualizarRolRegistro(rol: RolUsuario) {
        if (rol.esRolPublico()) {
            _uiState.update { it.copy(rolSeleccionado = rol) }
        }
    }

    fun limpiarMensajesAuth() {
        _authEstado.update { it.copy(errorGeneral = null, mensajeExito = null) }
    }

    fun limpiarErroresLogin() {
        _loginErrores.value = LoginErrores()
        limpiarMensajesAuth()
    }

    fun validarFormulario(): Boolean {
        val datos = _uiState.value
        val nuevosErrores = UsuarioValidator.validarRegistro(
            nombre = datos.nombre,
            correo = datos.correo,
            clave = datos.clave,
            direccion = datos.direccion,
            rol = datos.rolSeleccionado
        )
        _errores.value = nuevosErrores
        return UsuarioValidator.esRegistroValido(nuevosErrores)
    }

    fun registrarCuenta(resultado: (Boolean) -> Unit) {
        if (_authEstado.value.cargando) return
        if (!validarFormulario()) {
            resultado(false)
            return
        }

        val datos = _uiState.value
        _authEstado.value = AuthEstadoUi(cargando = true)

        viewModelScope.launch {
            try {
                when (val respuesta = usuarioRepository.registrarCuenta(
                    nombre = datos.nombre,
                    correo = datos.correo,
                    direccion = datos.direccion,
                    clave = datos.clave,
                    rol = datos.rolSeleccionado
                )) {
                    is ResultadoApi.Exito -> {
                        val guardado = convertirUsuario(respuesta.datos)
                        _usuarioActual.value = guardado
                        sesionStorage?.guardarSesion(guardado)
                        _uiState.value = UsuarioUiState()
                        _authEstado.value = AuthEstadoUi(
                            cargando = false,
                            mensajeExito = "Cuenta creada correctamente."
                        )
                        resultado(true)
                    }

                    is ResultadoApi.Error -> {
                        _errores.update { it.copy(correo = respuesta.mensaje) }
                        _authEstado.value = AuthEstadoUi(
                            cargando = false,
                            errorGeneral = respuesta.mensaje
                        )
                        resultado(false)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _authEstado.value = AuthEstadoUi(
                    cargando = false,
                    errorGeneral = "No se pudo conectar con el servidor."
                )
                resultado(false)
            }
        }
    }

    fun iniciarSesion(
        correo: String,
        clave: String,
        resultado: (Boolean) -> Unit
    ) {
        if (_authEstado.value.cargando) return

        val validacion = UsuarioValidator.validarLogin(correo, clave)
        _loginErrores.value = validacion
        if (!validacion.esValido()) {
            _authEstado.value = AuthEstadoUi(
                cargando = false,
                errorGeneral = validacion.correo ?: validacion.clave
            )
            resultado(false)
            return
        }

        _authEstado.value = AuthEstadoUi(cargando = true)

        viewModelScope.launch {
            try {
                when (val respuesta = usuarioRepository.validarCredenciales(correo, clave)) {
                    is ResultadoApi.Exito -> {
                        val guardado = convertirUsuario(respuesta.datos)
                        _usuarioActual.value = guardado
                        sesionStorage?.guardarSesion(guardado)
                        _authEstado.value = AuthEstadoUi(
                            cargando = false,
                            mensajeExito = "Sesión iniciada correctamente."
                        )
                        resultado(true)
                    }

                    is ResultadoApi.Error -> {
                        _authEstado.value = AuthEstadoUi(
                            cargando = false,
                            errorGeneral = respuesta.mensaje
                        )
                        resultado(false)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _authEstado.value = AuthEstadoUi(
                    cargando = false,
                    errorGeneral = "No se pudo conectar con el servidor."
                )
                resultado(false)
            }
        }
    }

    fun actualizarPerfil(
        nombre: String,
        correo: String,
        direccion: String,
        claveActual: String = "",
        nuevaClave: String = ""
    ) {
        val actual = _usuarioActual.value ?: return
        if (_perfilEstado.value.cargando) return

        val erroresValidacion = UsuarioValidator.validarPerfil(
            nombre = nombre,
            correo = correo,
            direccion = direccion,
            claveActual = claveActual,
            nuevaClave = nuevaClave
        )
        if (!erroresValidacion.esValido()) {
            _perfilEstado.value = PerfilEstadoUi(
                cargando = false,
                errores = erroresValidacion,
                errorGeneral = "Revisa los campos marcados antes de guardar."
            )
            return
        }

        _perfilEstado.value = PerfilEstadoUi(cargando = true)

        viewModelScope.launch {
            try {
                when (val respuesta = usuarioRepository.actualizarPerfil(
                    id = actual.id,
                    token = actual.token,
                    nombre = nombre,
                    correo = correo,
                    direccion = direccion,
                    claveActual = claveActual,
                    nuevaClave = nuevaClave
                )) {
                    is ResultadoApi.Exito -> {
                        val actualizado = convertirUsuario(respuesta.datos).let {
                            if (it.token.isBlank()) it.copy(token = actual.token) else it
                        }
                        _usuarioActual.value = actualizado
                        sesionStorage?.guardarSesion(actualizado)
                        _perfilEstado.value = PerfilEstadoUi(
                            cargando = false,
                            mensajeExito = "Perfil actualizado correctamente."
                        )
                    }

                    is ResultadoApi.Error -> {
                        _perfilEstado.value = PerfilEstadoUi(
                            cargando = false,
                            errorGeneral = respuesta.mensaje
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _perfilEstado.value = PerfilEstadoUi(
                    cargando = false,
                    errorGeneral = "No se pudo actualizar el perfil."
                )
            }
        }
    }

    fun limpiarMensajePerfil() {
        _perfilEstado.update { it.copy(mensajeExito = null, errorGeneral = null, errores = PerfilErrores()) }
    }

    // --- Recuperación de contraseña ---
    fun actualizarCorreoRecuperacion(valor: String) {
        _recuperacionEstado.update {
            it.copy(correo = valor, errores = it.errores.copy(correo = null), errorGeneral = null)
        }
    }

    fun actualizarNombreVerificacion(valor: String) {
        _recuperacionEstado.update {
            it.copy(
                nombreVerificacion = valor,
                errores = it.errores.copy(nombreVerificacion = null),
                errorGeneral = null
            )
        }
    }

    fun actualizarCodigoRecuperacion(valor: String) {
        if (valor.length <= 6 && valor.all { it.isDigit() }) {
            _recuperacionEstado.update {
                it.copy(codigo = valor, errores = it.errores.copy(codigo = null), errorGeneral = null)
            }
        }
    }

    fun actualizarNuevaClaveRecuperacion(valor: String) {
        _recuperacionEstado.update {
            it.copy(
                nuevaClave = valor,
                errores = it.errores.copy(nuevaClave = null),
                errorGeneral = null
            )
        }
    }

    fun reiniciarRecuperacion() {
        _recuperacionEstado.value = RecuperacionEstadoUi()
    }

    fun solicitarCodigoRecuperacion() {
        val estado = _recuperacionEstado.value
        if (estado.cargando) return

        val errores = UsuarioValidator.validarSolicitudRecuperacion(
            correo = estado.correo,
            nombreVerificacion = estado.nombreVerificacion
        )
        if (errores.correo != null || errores.nombreVerificacion != null) {
            _recuperacionEstado.update { it.copy(errores = errores) }
            return
        }

        _recuperacionEstado.update { it.copy(cargando = true, errorGeneral = null, mensaje = null) }

        viewModelScope.launch {
            when (val res = usuarioRepository.solicitarRecuperacion(estado.correo, estado.nombreVerificacion)) {
                is ResultadoApi.Exito -> {
                    _recuperacionEstado.update {
                        it.copy(
                            cargando = false,
                            pasoCodigoEnviado = true,
                            mensaje = res.datos.mensaje,
                            errorGeneral = null
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _recuperacionEstado.update {
                        it.copy(cargando = false, errorGeneral = res.mensaje)
                    }
                }
            }
        }
    }

    fun confirmarRecuperacion() {
        val estado = _recuperacionEstado.value
        if (estado.cargando) return

        val errores = UsuarioValidator.validarConfirmacionRecuperacion(
            correo = estado.correo,
            codigo = estado.codigo,
            nuevaClave = estado.nuevaClave
        )
        if (errores.correo != null || errores.codigo != null || errores.nuevaClave != null) {
            _recuperacionEstado.update { it.copy(errores = errores) }
            return
        }

        _recuperacionEstado.update { it.copy(cargando = true, errorGeneral = null, mensaje = null) }

        viewModelScope.launch {
            when (val res = usuarioRepository.confirmarRecuperacion(
                correo = estado.correo,
                codigo = estado.codigo,
                nuevaClave = estado.nuevaClave
            )) {
                is ResultadoApi.Exito -> {
                    _recuperacionEstado.update {
                        it.copy(
                            cargando = false,
                            recuperacionCompletada = true,
                            mensaje = res.datos.mensaje,
                            errorGeneral = null
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _recuperacionEstado.update {
                        it.copy(cargando = false, errorGeneral = res.mensaje)
                    }
                }
            }
        }
    }

    // --- Administración de usuarios (solo ADMIN) ---
    fun cargarUsuariosAdmin() {
        val actual = _usuarioActual.value ?: return
        if (!actual.rol.puedeAdministrarUsuarios()) {
            _adminEstado.update { it.copy(error = "Solo un administrador puede ver los usuarios.") }
            return
        }
        if (_adminEstado.value.cargando) return

        _adminEstado.update { it.copy(cargando = true, error = null, mensaje = null) }

        viewModelScope.launch {
            when (val empresas = usuarioRepository.listarEmpresas(actual.token)) {
                is ResultadoApi.Exito -> _adminEstado.update { it.copy(empresas = empresas.datos) }
                is ResultadoApi.Error -> Unit
            }
            when (val res = usuarioRepository.listarUsuarios(actual.token)) {
                is ResultadoApi.Exito -> {
                    _adminEstado.update {
                        it.copy(cargando = false, usuarios = res.datos, error = null)
                    }
                }

                is ResultadoApi.Error -> {
                    _adminEstado.update {
                        it.copy(cargando = false, error = res.mensaje)
                    }
                }
            }
        }
    }

    fun cargarEmpresasDisponibles() {
        val actual = _usuarioActual.value ?: return
        if (!actual.rol.puedeGestionarSolicitudes()) return
        viewModelScope.launch {
            when (val res = usuarioRepository.listarEmpresas(actual.token)) {
                is ResultadoApi.Exito -> _adminEstado.update { it.copy(empresas = res.datos) }
                is ResultadoApi.Error -> _adminEstado.update { it.copy(error = res.mensaje) }
            }
        }
    }

    fun invitarCuentaAdmin(correo: String, rol: RolUsuario) {
        val actual = _usuarioActual.value ?: return
        if (!actual.rol.puedeAdministrarUsuarios() || rol == RolUsuario.DONANTE) return
        viewModelScope.launch {
            when (val res = usuarioRepository.invitarCuenta(
                actual.token,
                InvitarCuentaRequest(correo.trim().lowercase(), rol.name)
            )) {
                is ResultadoApi.Exito -> _adminEstado.update {
                    it.copy(invitacion = res.datos, mensaje = "Invitación creada. Comparte el código de forma privada.", error = null)
                }
                is ResultadoApi.Error -> _adminEstado.update { it.copy(error = res.mensaje, invitacion = null) }
            }
        }
    }

    fun aceptarInvitacion(codigo: String, nombre: String, clave: String, direccion: String, resultado: (Boolean) -> Unit) {
        if (_authEstado.value.cargando) return
        _authEstado.value = AuthEstadoUi(cargando = true)
        viewModelScope.launch {
            when (val res = usuarioRepository.aceptarInvitacion(
                AceptarInvitacionRequest(codigo.trim(), nombre.trim(), clave, direccion.trim())
            )) {
                is ResultadoApi.Exito -> {
                    val guardado = convertirUsuario(res.datos)
                    _usuarioActual.value = guardado
                    sesionStorage?.guardarSesion(guardado)
                    _authEstado.value = AuthEstadoUi(mensajeExito = "Cuenta interna activada.")
                    resultado(true)
                }
                is ResultadoApi.Error -> {
                    _authEstado.value = AuthEstadoUi(errorGeneral = res.mensaje)
                    resultado(false)
                }
            }
        }
    }

    fun cambiarRolUsuario(idUsuario: Long, nuevoRol: RolUsuario, activo: Boolean) {
        val actual = _usuarioActual.value ?: return
        if (!actual.rol.puedeAdministrarUsuarios()) return

        _adminEstado.update { it.copy(cargando = true, error = null, mensaje = null) }

        viewModelScope.launch {
            when (val res = usuarioRepository.cambiarRol(idUsuario, actual.token, nuevoRol, activo)) {
                is ResultadoApi.Exito -> {
                    val lista = _adminEstado.value.usuarios.map {
                        if (it.id == idUsuario) res.datos else it
                    }
                    _adminEstado.update {
                        it.copy(
                            cargando = false,
                            usuarios = lista,
                            mensaje = "Rol actualizado a ${nuevoRol.etiqueta}."
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _adminEstado.update {
                        it.copy(cargando = false, error = res.mensaje)
                    }
                }
            }
        }
    }

    fun eliminarUsuarioAdmin(idUsuario: Long) {
        val actual = _usuarioActual.value ?: return
        if (!actual.rol.puedeAdministrarUsuarios()) return

        _adminEstado.update { it.copy(cargando = true, error = null, mensaje = null) }

        viewModelScope.launch {
            when (val res = usuarioRepository.eliminarUsuario(idUsuario, actual.token)) {
                is ResultadoApi.Exito -> {
                    _adminEstado.update {
                        it.copy(
                            cargando = false,
                            usuarios = it.usuarios.filterNot { u -> u.id == idUsuario },
                            mensaje = "Usuario eliminado correctamente."
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _adminEstado.update {
                        it.copy(cargando = false, error = res.mensaje)
                    }
                }
            }
        }
    }

    // --- Foto de perfil local ---
    fun cargarFotoPerfilLocal() {
        val storage = fotoStorage ?: return
        viewModelScope.launch {
            _fotoPerfil.value = withContext(Dispatchers.IO) {
                storage.cargarFotoPerfil()
            }
        }
    }

    fun guardarFotoPerfilLocal(bitmap: Bitmap, onResultado: (Boolean) -> Unit) {
        val storage = fotoStorage ?: return
        viewModelScope.launch {
            val guardada = withContext(Dispatchers.IO) {
                storage.guardarFotoPerfil(bitmap)
            }
            if (guardada) {
                _fotoPerfil.value = bitmap
            }
            onResultado(guardada)
        }
    }

    fun eliminarFotoPerfilLocal(onResultado: (Boolean) -> Unit) {
        val storage = fotoStorage ?: return
        viewModelScope.launch {
            val eliminada = withContext(Dispatchers.IO) {
                storage.eliminarFotoPerfil()
            }
            if (eliminada) {
                _fotoPerfil.value = null
            }
            onResultado(eliminada)
        }
    }

    private fun convertirUsuario(usuario: UsuarioResponse): UsuarioGuardado {
        return UsuarioGuardado(
            id = usuario.id,
            nombre = usuario.nombre,
            correo = usuario.correo,
            direccion = usuario.direccion,
            rol = RolUsuario.desdeTexto(usuario.rol),
            activo = usuario.activo,
            token = usuario.token.orEmpty(),
            empresaId = usuario.empresaId,
            empresaNombre = usuario.empresaNombre
        )
    }
}
