package com.example.corpaliv.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpaliv.model.EstadoSolicitud
import com.example.corpaliv.model.SolicitudColaboracion
import com.example.corpaliv.ui.viewmodel.SolicitudViewModel
import com.example.corpaliv.ui.viewmodel.UsuarioViewModel
import java.io.File

@Composable
fun SolicitudesScreen(
    solicitudViewModel: SolicitudViewModel,
    usuarioViewModel: UsuarioViewModel,
    onVolverClick: () -> Unit
) {
    val estado by solicitudViewModel.uiState.collectAsState()
    val usuarioActual by usuarioViewModel.usuarioActual.collectAsState()
    val empresasEstado by usuarioViewModel.adminEstado.collectAsState()

    val token = usuarioActual?.token.orEmpty()
    val puedeGestionar = usuarioActual?.rol?.puedeGestionarSolicitudes() == true
    val esEncargado = usuarioActual?.rol == com.example.corpaliv.model.RolUsuario.ENCARGADO_EMPRESA
    val esAdmin = usuarioActual?.rol?.puedeAdministrarUsuarios() == true

    var filtroEstado by remember { mutableStateOf<EstadoSolicitud?>(null) }
    var solicitudRevisar by remember { mutableStateOf<SolicitudColaboracion?>(null) }
    var solicitudEliminar by remember { mutableStateOf<SolicitudColaboracion?>(null) }
    var solicitudAsignar by remember { mutableStateOf<SolicitudColaboracion?>(null) }
    var solicitudContacto by remember { mutableStateOf<SolicitudColaboracion?>(null) }

    LaunchedEffect(puedeGestionar, esEncargado, token) {
        if (puedeGestionar && token.isNotBlank()) usuarioViewModel.cargarEmpresasDisponibles()
        if ((puedeGestionar || esEncargado) && token.isNotBlank()) {
            solicitudViewModel.cargarSolicitudes(token)
        }
    }

    val filtradas = remember(estado.solicitudes, filtroEstado) {
        if (filtroEstado == null) estado.solicitudes
        else estado.solicitudes.filter { it.obtenerEstadoEnum() == filtroEstado }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "CORPALIV · COORDINACIÓN",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Gestión de solicitudes",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (esEncargado) "Solicitudes asignadas a tu empresa. Contacta solo a personas que autorizaron el contacto."
                else "Coordinación revisa, asigna y actualiza las solicitudes recibidas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if ((!puedeGestionar && !esEncargado) || token.isBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Acceso restringido",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Solo los roles Coordinador o Administrador pueden visualizar y evaluar solicitudes de terceros.",
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🤝", style = MaterialTheme.typography.headlineMedium)
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${estado.totalSolicitudes}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (estado.totalSolicitudes == 1) "Solicitud registrada" else "Solicitudes registradas",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filtroEstado == null,
                        onClick = { filtroEstado = null },
                        label = { Text("Todas") }
                    )
                    EstadoSolicitud.entries.forEach { est ->
                        FilterChip(
                            selected = filtroEstado == est,
                            onClick = { filtroEstado = est },
                            label = { Text(est.etiqueta) }
                        )
                    }
                }
            }

            estado.mensaje?.let { msg ->
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEAF6F0)
                    ) {
                        Text(msg, modifier = Modifier.padding(12.dp), color = Color(0xFF17694D), fontSize = 13.sp)
                    }
                }
            }

            if (estado.cargando) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text("Cargando solicitudes...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else if (estado.error != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("No se pudieron cargar los datos", fontWeight = FontWeight.Bold)
                            Text(estado.error ?: "Error inesperado.")
                            Button(
                                onClick = { solicitudViewModel.cargarSolicitudes(token) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
            } else if (filtradas.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("📋", style = MaterialTheme.typography.headlineLarge)
                            Text("No hay solicitudes en esta categoría", fontWeight = FontWeight.Bold)
                            OutlinedButton(
                                onClick = { solicitudViewModel.cargarSolicitudes(token) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Actualizar listado")
                            }
                        }
                    }
                }
            } else {
                items(items = filtradas, key = { it.id }) { solicitud ->
                    SolicitudCard(
                        solicitud = solicitud,
                        esAdmin = esAdmin,
                        esEncargado = esEncargado,
                        onEvaluarClick = { solicitudRevisar = solicitud },
                        onEliminarClick = { solicitudEliminar = solicitud },
                        onAsignarClick = { solicitudAsignar = solicitud },
                        onContactoClick = { solicitudContacto = solicitud }
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onVolverClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("← Volver")
            }
        }
    }

    solicitudRevisar?.let { sol ->
        var estadoNuevo by remember(sol) { mutableStateOf(sol.obtenerEstadoEnum()) }
        var nota by remember(sol) { mutableStateOf(sol.comentarioGestion.orEmpty()) }

        AlertDialog(
            onDismissRequest = { solicitudRevisar = null },
            title = { Text("Evaluar solicitud de ${sol.nombre}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EstadoSolicitud.entries.forEach { est ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = estadoNuevo == est,
                                onClick = { estadoNuevo = est }
                            )
                            Text(est.etiqueta)
                        }
                    }
                    OutlinedTextField(
                        value = nota,
                        onValueChange = { nota = it },
                        label = { Text("Comentario de gestión") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        solicitudViewModel.actualizarEstadoSolicitud(
                            id = sol.id,
                            estado = estadoNuevo,
                            comentarioGestion = nota,
                            token = token
                        )
                        solicitudRevisar = null
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { solicitudRevisar = null }) { Text("Cancelar") }
            }
        )
    }

    solicitudEliminar?.let { sol ->
        AlertDialog(
            onDismissRequest = { solicitudEliminar = null },
            title = { Text("¿Eliminar solicitud?") },
            text = { Text("Se eliminará permanentemente la solicitud de ${sol.nombre}.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        solicitudViewModel.eliminarSolicitud(sol.id, token)
                        solicitudEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { solicitudEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    solicitudAsignar?.let { sol ->
        val empresaCorpaliv = empresasEstado.empresas.firstOrNull { it.nombre.equals("CORPALIV", ignoreCase = true) }
        AlertDialog(
            onDismissRequest = { solicitudAsignar = null },
            title = { Text("Asignar solicitud") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (empresaCorpaliv == null) "No se encontró el equipo CORPALIV. Actualiza la lista de empresas e inténtalo otra vez." else "La solicitud se asignará al equipo CORPALIV.")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    empresaCorpaliv?.let { solicitudViewModel.asignarEmpresaSolicitud(sol.id, it.id, token) }
                    solicitudAsignar = null
                }, enabled = empresaCorpaliv != null) { Text("Asignar") }
            },
            dismissButton = { TextButton(onClick = { solicitudAsignar = null }) { Text("Cancelar") } }
        )
    }

    solicitudContacto?.let { sol ->
        var nota by remember(sol) { mutableStateOf(sol.gestionEmpresa.orEmpty()) }
        AlertDialog(
            onDismissRequest = { solicitudContacto = null },
            title = { Text("Seguimiento de contacto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${sol.nombre} · ${sol.correo}\nTeléfono: ${sol.telefono}")
                    OutlinedTextField(nota, { nota = it }, label = { Text("Resultado del contacto") }, minLines = 2)
                }
            },
            confirmButton = { TextButton(onClick = { solicitudViewModel.registrarContactoEmpresa(sol.id, nota, token); solicitudContacto = null }, enabled = nota.isNotBlank()) { Text("Guardar") } },
            dismissButton = { TextButton(onClick = { solicitudContacto = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun SolicitudCard(
    solicitud: SolicitudColaboracion,
    esAdmin: Boolean,
    esEncargado: Boolean,
    onEvaluarClick: () -> Unit,
    onEliminarClick: () -> Unit,
    onAsignarClick: () -> Unit,
    onContactoClick: () -> Unit
) {
    val context = LocalContext.current

    val bitmap = solicitud.rutaFotografia
        ?.takeIf { it.isNotBlank() }
        ?.let { nombreArchivo ->
            BitmapFactory.decodeFile(File(context.filesDir, nombreArchivo).absolutePath)
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Fotografía de ${solicitud.nombre}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("👤", style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = solicitud.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        BadgeEstado(solicitud.obtenerEstadoEnum())
                    }

                    Text(
                        text = solicitud.correo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "${solicitud.edad} años · ${solicitud.obtenerTipoEnum().etiqueta}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DatoSolicitud("Disponibilidad", solicitud.fechaDisponibilidad)
                    DatoSolicitud("Motivo de colaboración", solicitud.motivo)
                    solicitud.comentarioGestion?.takeIf { it.isNotBlank() }?.let {
                        DatoSolicitud("Nota de gestión", it)
                    }
                }
            }

            PreferenciaSolicitud("Acepta contacto", solicitud.aceptaContacto)
            solicitud.empresaAsignadaId?.let { DatoSolicitud("Empresa asignada", "ID $it") }
            solicitud.gestionEmpresa?.takeIf { it.isNotBlank() }?.let { DatoSolicitud("Seguimiento empresa", it) }
            if (esEncargado && !solicitud.aceptaContacto) {
                Text("No autorizó contacto; datos de contacto protegidos.", color = MaterialTheme.colorScheme.error)
            }
            if (solicitud.aceptaContacto) {
                DatoSolicitud("Teléfono", solicitud.telefono)
            }
            PreferenciaSolicitud("Disponibilidad regular", solicitud.disponibilidadRegular)
            PreferenciaSolicitud("Recibir novedades", solicitud.recibirNovedades)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (esEncargado) {
                    Button(onClick = onContactoClick, enabled = solicitud.aceptaContacto, modifier = Modifier.weight(1f)) {
                        Text(if (solicitud.gestionEmpresa.isNullOrBlank()) "Registrar contacto" else "Actualizar seguimiento", fontSize = 11.sp)
                    }
                } else {
                    Button(onClick = onEvaluarClick, modifier = Modifier.weight(1f)) {
                        Text("Evaluar estado", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onAsignarClick, modifier = Modifier.weight(1f)) {
                        Text("Asignar empresa", fontSize = 11.sp)
                    }
                }

                if (esAdmin) {
                    OutlinedButton(
                        onClick = onEliminarClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Eliminar", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DatoSolicitud(etiqueta: String, valor: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor.ifBlank { "No especificado" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun PreferenciaSolicitud(etiqueta: String, valor: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = etiqueta, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (valor) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = if (valor) "Sí" else "No",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
