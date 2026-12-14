package com.example.corpaliv.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpaliv.model.EstadoSolicitud
import com.example.corpaliv.model.SolicitudColaboracion
import com.example.corpaliv.ui.components.FechaPickerDialog
import com.example.corpaliv.ui.viewmodel.SolicitudViewModel
import com.example.corpaliv.ui.viewmodel.UsuarioViewModel
import com.example.corpaliv.validation.SolicitudValidator

@Composable
fun MisColaboracionesScreen(
    onVolverClick: () -> Unit,
    solicitudViewModel: SolicitudViewModel,
    usuarioViewModel: UsuarioViewModel
) {
    val estado by solicitudViewModel.uiState.collectAsState()
    val usuarioActual by usuarioViewModel.usuarioActual.collectAsState()

    var solicitudEliminar by remember { mutableStateOf<SolicitudColaboracion?>(null) }
    var solicitudEditando by remember { mutableStateOf<SolicitudColaboracion?>(null) }

    val correoUsuario = usuarioActual?.correo.orEmpty().trim().lowercase()
    val tokenUsuario = usuarioActual?.token.orEmpty()



    LaunchedEffect(correoUsuario, tokenUsuario) {
        if (correoUsuario.isNotBlank() && tokenUsuario.isNotBlank()) {
            solicitudViewModel.cargarSolicitudesPropias(correoUsuario, tokenUsuario)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Mis colaboraciones",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text("Aquí puedes consultar, editar o eliminar las solicitudes que has enviado a CORPALIV.")

        if (estado.desdeCacheLocal) {
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFFF4E5)
            ) {
                Text(
                    text = "Modo sin conexión: mostrando tus solicitudes guardadas localmente.",
                    modifier = Modifier.padding(10.dp),
                    fontSize = 12.sp,
                    color = Color(0xFF7A4F01)
                )
            }
        }

        estado.mensaje?.let {
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFEAF6F0)
            ) {
                Text(it, modifier = Modifier.padding(10.dp), color = Color(0xFF17694D), fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(14.dp))

        when {
            correoUsuario.isBlank() || tokenUsuario.isBlank() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("No hay una cuenta identificada.")
                        Text("Inicia sesión para consultar tus colaboraciones.")
                    }
                }
            }

            estado.cargando -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("Cargando tus colaboraciones...")
            }

            estado.error != null -> {
                Text(
                    text = estado.error ?: "No se pudieron cargar tus solicitudes.",
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { solicitudViewModel.cargarSolicitudesPropias(correoUsuario, tokenUsuario) }) {
                    Text("Reintentar")
                }
            }

            else -> {
                val solicitudesPropias = estado.solicitudes.filter {
                    it.propietarioCorreo.trim().lowercase() == correoUsuario
                }

                if (solicitudesPropias.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("♡", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                            Text("Todavía no tienes solicitudes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text("Cuando envíes una solicitud de colaboración, aparecerá aquí.")
                        }
                    }
                } else {
                    Text(
                        text = "Tus solicitudes: ${solicitudesPropias.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = solicitudesPropias, key = { it.id }) { solicitud ->
                            val estadoSolicitud = solicitud.obtenerEstadoEnum()
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            solicitud.nombre,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        BadgeEstado(estadoSolicitud)
                                    }

                                    Text("Tipo: ${solicitud.obtenerTipoEnum().etiqueta}", fontSize = 13.sp)
                                    Text("Correo: ${solicitud.correo}", fontSize = 13.sp)
                                    Text("Disponibilidad: ${solicitud.fechaDisponibilidad}", fontSize = 13.sp)
                                    Text("Motivo: ${solicitud.motivo}", fontSize = 13.sp)

                                    solicitud.comentarioGestion?.takeIf { it.isNotBlank() }?.let { nota ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = "Respuesta coordinación: $nota",
                                                modifier = Modifier.padding(8.dp),
                                                fontSize = 12.sp
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { solicitudEditando = solicitud },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Editar solicitud", fontSize = 12.sp)
                                        }

                                        OutlinedButton(
                                            onClick = { solicitudEliminar = solicitud },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                "Eliminar",
                                                color = MaterialTheme.colorScheme.error,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedButton(
            onClick = onVolverClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Volver a mi perfil")
        }
    }

    solicitudEliminar?.let { solicitud ->
        AlertDialog(
            onDismissRequest = { solicitudEliminar = null },
            title = { Text("¿Eliminar tu solicitud?") },
            text = { Text("Esta acción eliminará la solicitud del servidor y no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        solicitudViewModel.eliminarSolicitud(solicitud.id, tokenUsuario)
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

    solicitudEditando?.let { original ->
        var fechaEdit by remember(original) { mutableStateOf(original.fechaDisponibilidad) }
        var motivoEdit by remember(original) { mutableStateOf(original.motivo) }
        var aceptaContactoEdit by remember(original) { mutableStateOf(original.aceptaContacto) }
        var telefonoEdit by remember(original) { mutableStateOf(original.telefono) }
        var regularEdit by remember(original) { mutableStateOf(original.disponibilidadRegular) }
        var novedadesEdit by remember(original) { mutableStateOf(original.recibirNovedades) }
        var mostrarPicker by remember { mutableStateOf(false) }

        val errorFecha = SolicitudValidator.validarFecha(fechaEdit)
        val errorMotivo = SolicitudValidator.validarMotivo(motivoEdit)
        val errorTelefono = SolicitudValidator.validarTelefono(telefonoEdit, aceptaContactoEdit)

        AlertDialog(
            onDismissRequest = { solicitudEditando = null },
            title = { Text("Editar solicitud") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = fechaEdit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha disponibilidad") },
                        trailingIcon = {
                            IconButton(onClick = { mostrarPicker = true }) {
                                Icon(Icons.Default.DateRange, "Cambiar fecha")
                            }
                        },
                        isError = errorFecha != null,
                        supportingText = { errorFecha?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (mostrarPicker) {
                        FechaPickerDialog(
                            onFechaSeleccionada = { fechaEdit = it },
                            onDismiss = { mostrarPicker = false }
                        )
                    }

                    OutlinedTextField(
                        value = motivoEdit,
                        onValueChange = { motivoEdit = it },
                        label = { Text("Motivo de colaboración") },
                        isError = errorMotivo != null,
                        supportingText = { errorMotivo?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = aceptaContactoEdit, onCheckedChange = { aceptaContactoEdit = it })
                        Text("Acepta contacto telefónico", fontSize = 13.sp)
                    }

                    if (aceptaContactoEdit) {
                        OutlinedTextField(
                            value = telefonoEdit,
                            onValueChange = { telefonoEdit = it },
                            label = { Text("Teléfono") },
                            isError = errorTelefono != null,
                            supportingText = { errorTelefono?.let { Text(it) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = regularEdit, onCheckedChange = { regularEdit = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Disponibilidad regular", fontSize = 13.sp)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = novedadesEdit, onCheckedChange = { novedadesEdit = it })
                        Spacer(Modifier.width(8.dp))
                        Text("Recibir novedades", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = errorFecha == null && errorMotivo == null && errorTelefono == null,
                    onClick = {
                        solicitudViewModel.actualizarSolicitud(
                            solicitud = original.copy(
                                fechaDisponibilidad = fechaEdit.trim(),
                                motivo = motivoEdit.trim(),
                                aceptaContacto = aceptaContactoEdit,
                                telefono = if (aceptaContactoEdit) telefonoEdit.trim() else "",
                                disponibilidadRegular = regularEdit,
                                recibirNovedades = novedadesEdit
                            ),
                            token = tokenUsuario,
                            recargarPropiasCorreo = correoUsuario
                        )
                        solicitudEditando = null
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { solicitudEditando = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun BadgeEstado(estado: EstadoSolicitud) {
    val (fondo, textoColor) = when (estado) {
        EstadoSolicitud.PENDIENTE -> Color(0xFFFFF4E5) to Color(0xFF8A5A00)
        EstadoSolicitud.EN_REVISION -> Color(0xFFE3ECFA) to Color(0xFF102C50)
        EstadoSolicitud.APROBADA -> Color(0xFFEAF6F0) to Color(0xFF17694D)
        EstadoSolicitud.RECHAZADA -> Color(0xFFFDECEC) to Color(0xFFB3261E)
    }
    Surface(shape = RoundedCornerShape(8.dp), color = fondo) {
        Text(
            text = estado.etiqueta,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            color = textoColor,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}
