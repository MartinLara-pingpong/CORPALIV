package com.example.corpaliv.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpaliv.data.AlmacenamientoFotos
import com.example.corpaliv.data.PerfilFotoStorage
import com.example.corpaliv.data.ResultadoApi
import com.example.corpaliv.data.SolicitudDataStore
import com.example.corpaliv.data.SolicitudRepository
import com.example.corpaliv.data.SolicitudesLocalCache
import com.example.corpaliv.model.EstadoSolicitud
import com.example.corpaliv.model.SolicitudColaboracion
import com.example.corpaliv.model.TipoColaboracion
import com.example.corpaliv.validation.SolicitudValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SolicitudErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val telefono: String? = null,
    val edad: String? = null,
    val fecha: String? = null,
    val motivo: String? = null,
    val contacto: String? = null
)

data class SolicitudFormularioState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val edad: String = "",
    val fecha: String = "",
    val motivo: String = "",
    val tipoColaboracion: TipoColaboracion = TipoColaboracion.VOLUNTARIADO,
    val aceptaContacto: Boolean = false,
    val disponibilidadRegular: Boolean = false,
    val recibirNovedades: Boolean = false,
    val fotografia: Bitmap? = null,
    val errorFotografia: String? = null,
    val errores: SolicitudErrores = SolicitudErrores()
)

data class SolicitudUiState(
    val enviando: Boolean = false,
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null,
    val desdeCacheLocal: Boolean = false,
    val totalSolicitudes: Int = 0,
    val solicitudes: List<SolicitudColaboracion> = emptyList()
)

class SolicitudViewModel(
    application: Application,
    private val solicitudRepository: SolicitudRepository,
    private val fotoStorage: AlmacenamientoFotos?
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        solicitudRepository = SolicitudRepository(
            localCache = SolicitudDataStore(application.applicationContext)
        ),
        fotoStorage = PerfilFotoStorage(application.applicationContext)
    )

    private val _uiState = MutableStateFlow(SolicitudUiState())
    val uiState = _uiState.asStateFlow()

    private val _formularioState = MutableStateFlow(SolicitudFormularioState())
    val formularioState = _formularioState.asStateFlow()

    fun actualizarNombre(valor: String) {
        _formularioState.update {
            it.copy(nombre = valor, errores = it.errores.copy(nombre = null))
        }
    }

    fun actualizarCorreo(valor: String) {
        _formularioState.update {
            it.copy(correo = valor, errores = it.errores.copy(correo = null))
        }
    }

    fun actualizarTelefono(valor: String) {
        _formularioState.update {
            it.copy(telefono = valor, errores = it.errores.copy(telefono = null))
        }
    }

    fun actualizarEdad(valor: String) {
        if (valor.all { it.isDigit() }) {
            _formularioState.update {
                it.copy(edad = valor, errores = it.errores.copy(edad = null))
            }
        }
    }

    fun actualizarFecha(valor: String) {
        _formularioState.update {
            it.copy(fecha = valor, errores = it.errores.copy(fecha = null))
        }
    }

    fun actualizarMotivo(valor: String) {
        _formularioState.update {
            it.copy(motivo = valor, errores = it.errores.copy(motivo = null))
        }
    }

    fun actualizarTipoColaboracion(tipo: TipoColaboracion) {
        _formularioState.update { it.copy(tipoColaboracion = tipo) }
    }

    fun actualizarAceptaContacto(valor: Boolean) {
        _formularioState.update {
            it.copy(
                aceptaContacto = valor,
                telefono = if (valor) it.telefono else "",
                errores = it.errores.copy(contacto = null, telefono = null)
            )
        }
    }

    fun actualizarDisponibilidadRegular(valor: Boolean) {
        _formularioState.update { it.copy(disponibilidadRegular = valor) }
    }

    fun actualizarRecibirNovedades(valor: Boolean) {
        _formularioState.update { it.copy(recibirNovedades = valor) }
    }

    fun actualizarFotografia(bitmap: Bitmap?) {
        _formularioState.update {
            it.copy(fotografia = bitmap, errorFotografia = null)
        }
    }

    fun actualizarErrorFotografia(mensaje: String?) {
        _formularioState.update { it.copy(errorFotografia = mensaje) }
    }

    fun guardarFotografia(bitmap: Bitmap, idSolicitud: String): String? {
        return fotoStorage?.guardarFotoSolicitud(bitmap, idSolicitud)
    }

    fun validarFormulario(): Boolean {
        val formulario = _formularioState.value
        val resultado = SolicitudValidator.validar(
            nombre = formulario.nombre,
            correo = formulario.correo,
            edad = formulario.edad,
            fecha = formulario.fecha,
            motivo = formulario.motivo,
            aceptaContacto = formulario.aceptaContacto,
            telefono = formulario.telefono
        )

        val errores = SolicitudErrores(
            nombre = resultado.nombre,
            correo = resultado.correo,
            telefono = resultado.telefono,
            edad = resultado.edad,
            fecha = resultado.fecha,
            motivo = resultado.motivo,
            contacto = resultado.aceptaContacto
        )

        _formularioState.update { it.copy(errores = errores) }
        return resultado.esValido()
    }

    fun limpiarFormulario() {
        _formularioState.value = SolicitudFormularioState()
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensaje = null, error = null) }
    }

    fun guardarSolicitud(solicitud: SolicitudColaboracion, token: String) {
        if (_uiState.value.enviando) return
        if (token.isBlank()) {
            _uiState.update {
                it.copy(error = "Debes iniciar sesión para enviar una solicitud.")
            }
            return
        }

        _uiState.update {
            it.copy(enviando = true, mensaje = null, error = null)
        }

        viewModelScope.launch {
            when (val res = solicitudRepository.guardarSolicitud(solicitud, token)) {
                is ResultadoApi.Exito -> {
                    val actualizadas = _uiState.value.solicitudes + res.datos
                    _uiState.update {
                        it.copy(
                            enviando = false,
                            mensaje = "Solicitud guardada correctamente.",
                            error = null,
                            desdeCacheLocal = false,
                            solicitudes = actualizadas,
                            totalSolicitudes = actualizadas.size
                        )
                    }
                    limpiarFormulario()
                }

                is ResultadoApi.Error -> {
                    _uiState.update {
                        it.copy(enviando = false, error = res.mensaje)
                    }
                }
            }
        }
    }

    fun actualizarSolicitud(
        solicitud: SolicitudColaboracion,
        token: String,
        recargarPropiasCorreo: String? = null
    ) {
        if (_uiState.value.enviando || _uiState.value.cargando) return

        _uiState.update {
            it.copy(enviando = true, mensaje = null, error = null)
        }

        viewModelScope.launch {
            when (val res = solicitudRepository.actualizarSolicitud(solicitud, token)) {
                is ResultadoApi.Exito -> {
                    val lista = if (!recargarPropiasCorreo.isNullOrBlank()) {
                        when (val recarga = solicitudRepository.obtenerSolicitudesPorCorreo(recargarPropiasCorreo, token)) {
                            is ResultadoApi.Exito -> recarga.datos
                            is ResultadoApi.Error -> _uiState.value.solicitudes.map {
                                if (it.id == solicitud.id) res.datos else it
                            }
                        }
                    } else {
                        _uiState.value.solicitudes.map {
                            if (it.id == solicitud.id) res.datos else it
                        }
                    }

                    _uiState.update {
                        it.copy(
                            enviando = false,
                            solicitudes = lista,
                            totalSolicitudes = lista.size,
                            mensaje = "Solicitud actualizada correctamente.",
                            error = null
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _uiState.update {
                        it.copy(enviando = false, error = res.mensaje)
                    }
                }
            }
        }
    }

    fun actualizarEstadoSolicitud(
        id: String,
        estado: EstadoSolicitud,
        comentarioGestion: String?,
        token: String
    ) {
        if (_uiState.value.enviando) return

        _uiState.update { it.copy(enviando = true, mensaje = null, error = null) }

        viewModelScope.launch {
            when (val res = solicitudRepository.actualizarEstado(id, estado, comentarioGestion, token)) {
                is ResultadoApi.Exito -> {
                    val actualizadas = _uiState.value.solicitudes.map {
                        if (it.id == id) res.datos else it
                    }
                    _uiState.update {
                        it.copy(
                            enviando = false,
                            solicitudes = actualizadas,
                            totalSolicitudes = actualizadas.size,
                            mensaje = "Estado actualizado a ${estado.etiqueta}.",
                            error = null
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _uiState.update { it.copy(enviando = false, error = res.mensaje) }
                }
            }
        }
    }

    fun asignarEmpresaSolicitud(id: String, empresaId: Long, token: String) {
        ejecutarAccionSolicitud(id, "Colaboración asignada a la empresa.") {
            solicitudRepository.asignarEmpresa(id, empresaId, token)
        }
    }

    fun registrarContactoEmpresa(id: String, nota: String, token: String) {
        ejecutarAccionSolicitud(id, "Gestión de contacto registrada.") {
            solicitudRepository.registrarGestionEmpresa(id, nota, token)
        }
    }

    private fun ejecutarAccionSolicitud(
        id: String,
        exito: String,
        accion: suspend () -> ResultadoApi<SolicitudColaboracion>
    ) {
        if (_uiState.value.enviando) return
        _uiState.update { it.copy(enviando = true, error = null, mensaje = null) }
        viewModelScope.launch {
            when (val res = accion()) {
                is ResultadoApi.Exito -> {
                    val actualizadas = _uiState.value.solicitudes.map { if (it.id == id) res.datos else it }
                    _uiState.update { it.copy(enviando = false, solicitudes = actualizadas, mensaje = exito) }
                }
                is ResultadoApi.Error -> _uiState.update { it.copy(enviando = false, error = res.mensaje) }
            }
        }
    }

    fun eliminarSolicitud(id: String, token: String) {
        if (_uiState.value.enviando || _uiState.value.cargando) return

        _uiState.update { it.copy(enviando = true, mensaje = null, error = null) }

        viewModelScope.launch {
            when (val res = solicitudRepository.eliminarSolicitud(id, token)) {
                is ResultadoApi.Exito -> {
                    val restantes = _uiState.value.solicitudes.filterNot { it.id == id }
                    _uiState.update {
                        it.copy(
                            enviando = false,
                            solicitudes = restantes,
                            totalSolicitudes = restantes.size,
                            mensaje = "Solicitud eliminada correctamente.",
                            error = null
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _uiState.update {
                        it.copy(enviando = false, error = res.mensaje)
                    }
                }
            }
        }
    }

    fun cargarSolicitudes(token: String) {
        if (_uiState.value.cargando) return

        _uiState.update {
            it.copy(cargando = true, mensaje = null, error = null)
        }

        viewModelScope.launch {
            when (val res = solicitudRepository.obtenerSolicitudes(token)) {
                is ResultadoApi.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            solicitudes = res.datos,
                            totalSolicitudes = res.datos.size,
                            desdeCacheLocal = res.desdeCache,
                            error = null
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _uiState.update {
                        it.copy(cargando = false, error = res.mensaje)
                    }
                }
            }
        }
    }

    fun cargarSolicitudesPropias(correo: String, token: String) {
        if (_uiState.value.cargando) return

        _uiState.update {
            it.copy(cargando = true, mensaje = null, error = null)
        }

        viewModelScope.launch {
            when (val res = solicitudRepository.obtenerSolicitudesPorCorreo(correo, token)) {
                is ResultadoApi.Exito -> {
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            solicitudes = res.datos,
                            totalSolicitudes = res.datos.size,
                            desdeCacheLocal = res.desdeCache,
                            error = null
                        )
                    }
                }

                is ResultadoApi.Error -> {
                    _uiState.update {
                        it.copy(cargando = false, error = res.mensaje)
                    }
                }
            }
        }
    }
}
