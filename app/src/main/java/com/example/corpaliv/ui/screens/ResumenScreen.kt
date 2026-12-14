package com.example.corpaliv.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpaliv.model.RolUsuario
import com.example.corpaliv.ui.components.rememberAbrirCamara
import com.example.corpaliv.ui.components.rememberAbrirGaleria
import com.example.corpaliv.ui.components.rememberObtenerUbicacion
import com.example.corpaliv.ui.viewmodel.UsuarioViewModel

private val PerfilAzul = Color(0xFF102C50)
private val PerfilVerde = Color(0xFF35A879)
private val PerfilFondo = Color(0xFFF3F6FA)

@Composable
fun ResumenScreen(
    usuarioViewModel: UsuarioViewModel,
    onCerrarSesion: () -> Unit,
    onVolverInicio: () -> Unit,
    onMisColaboracionesClick: () -> Unit,
    onGestionSolicitudesClick: () -> Unit,
    onAdminUsuariosClick: () -> Unit
) {
    val usuarioActual by usuarioViewModel.usuarioActual.collectAsState()
    val perfilEstado by usuarioViewModel.perfilEstado.collectAsState()
    val fotoPerfil by usuarioViewModel.fotoPerfil.collectAsState()

    var mensajeFoto by remember { mutableStateOf("") }
    var editandoPerfil by remember { mutableStateOf(false) }

    var nombreEdit by remember(usuarioActual, editandoPerfil) {
        mutableStateOf(usuarioActual?.nombre.orEmpty())
    }
    var correoEdit by remember(usuarioActual, editandoPerfil) {
        mutableStateOf(usuarioActual?.correo.orEmpty())
    }
    var direccionEdit by remember(usuarioActual, editandoPerfil) {
        mutableStateOf(usuarioActual?.direccion.orEmpty())
    }
    var claveActualEdit by remember { mutableStateOf("") }
    var nuevaClaveEdit by remember { mutableStateOf("") }
    var mensajeUbicacion by remember { mutableStateOf<String?>(null) }
    var ubicacionCargando by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        usuarioViewModel.cargarFotoPerfilLocal()
    }

    LaunchedEffect(perfilEstado.mensajeExito) {
        if (perfilEstado.mensajeExito != null) {
            editandoPerfil = false
            claveActualEdit = ""
            nuevaClaveEdit = ""
        }
    }

    val abrirCamara = rememberAbrirCamara(
        onFoto = { bitmap ->
            if (bitmap != null) {
                usuarioViewModel.guardarFotoPerfilLocal(bitmap) { ok ->
                    mensajeFoto = if (ok) {
                        "Foto de perfil guardada desde cámara."
                    } else {
                        "No se pudo guardar la foto."
                    }
                }
            }
        },
        onPermisoDenegado = {
            mensajeFoto = "Permiso de cámara denegado. Puedes activarlo en Ajustes."
        }
    )

    val abrirGaleria = rememberAbrirGaleria(
        onImagen = { bitmap ->
            if (bitmap != null) {
                usuarioViewModel.guardarFotoPerfilLocal(bitmap) { ok ->
                    mensajeFoto = if (ok) {
                        "Foto de perfil actualizada desde galería."
                    } else {
                        "No se pudo guardar la imagen."
                    }
                }
            }
        },
        onPermisoDenegado = {
            mensajeFoto = "Permiso de galería denegado. Actívalo en Ajustes para elegir una foto."
        },
        onError = { err -> mensajeFoto = err }
    )

    val obtenerUbicacion = rememberObtenerUbicacion(
        onUbicacionObtenida = { dir ->
            direccionEdit = dir
            mensajeUbicacion = "Dirección actualizada desde ubicación del dispositivo."
        },
        onPermisoDenegado = {
            mensajeUbicacion = "Permiso de ubicación denegado."
        },
        onError = { err -> mensajeUbicacion = err },
        onCargando = { ubicacionCargando = it }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PerfilFondo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Mi perfil",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PerfilAzul
        )

        usuarioActual?.let { user ->
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = Color(0xFFEAF6F0)
            ) {
                Text(
                    text = user.rol.etiqueta,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    color = Color(0xFF17694D),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = when (user.rol) {
                            RolUsuario.DONANTE -> "Tu espacio de donante y colaborador"
                            RolUsuario.ENCARGADO_EMPRESA -> "Panel de ${user.empresaNombre ?: "empresa"}"
                            RolUsuario.COORDINADOR -> "Panel de coordinación"
                            RolUsuario.ADMIN -> "Panel de administración"
                        },
                        color = PerfilAzul,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = user.rol.descripcion,
                        color = Color(0xFF63738A),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        if (fotoPerfil != null) {
            Image(
                bitmap = fotoPerfil!!.asImageBitmap(),
                contentDescription = "Foto de perfil",
                modifier = Modifier
                    .size(132.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Surface(
                modifier = Modifier.size(110.dp),
                shape = CircleShape,
                color = PerfilAzul
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = usuarioActual?.iniciales() ?: "C",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { abrirCamara() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = PerfilAzul)
            ) {
                Text("📷 Cámara", fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = { abrirGaleria() },
                modifier = Modifier.weight(1f)
            ) {
                Text("🖼️ Galería", fontSize = 13.sp)
            }
        }

        if (fotoPerfil != null) {
            TextButton(
                onClick = {
                    usuarioViewModel.eliminarFotoPerfilLocal { eliminada ->
                        mensajeFoto = if (eliminada) "Foto de perfil eliminada." else "No se pudo eliminar la foto."
                    }
                }
            ) {
                Text("Eliminar foto de perfil", color = MaterialTheme.colorScheme.error)
            }
        }

        if (mensajeFoto.isNotBlank()) {
            Text(mensajeFoto, fontSize = 12.sp, color = Color(0xFF63738A))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Información de tu cuenta",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PerfilAzul
                    )

                    TextButton(
                        onClick = {
                            editandoPerfil = !editandoPerfil
                            usuarioViewModel.limpiarMensajePerfil()
                        }
                    ) {
                        Text(if (editandoPerfil) "Cancelar" else "Editar perfil")
                    }
                }

                if (!editandoPerfil) {
                    Text("Nombre: ${usuarioActual?.nombre.orEmpty()}")
                    Text("Correo: ${usuarioActual?.correo.orEmpty()}")
                    Text("Dirección: ${usuarioActual?.direccion.orEmpty()}")
                } else {
                    OutlinedTextField(
                        value = nombreEdit,
                        onValueChange = { nombreEdit = it },
                        label = { Text("Nombre completo") },
                        isError = perfilEstado.errores.nombre != null,
                        supportingText = { perfilEstado.errores.nombre?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = correoEdit,
                        onValueChange = { correoEdit = it },
                        label = { Text("Correo electrónico") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = perfilEstado.errores.correo != null,
                        supportingText = { perfilEstado.errores.correo?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = direccionEdit,
                        onValueChange = { direccionEdit = it },
                        label = { Text("Dirección") },
                        isError = perfilEstado.errores.direccion != null,
                        trailingIcon = {
                            IconButton(
                                onClick = { obtenerUbicacion() },
                                enabled = !ubicacionCargando
                            ) {
                                if (ubicacionCargando) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Obtener ubicación actual"
                                    )
                                }
                            }
                        },
                        supportingText = {
                            perfilEstado.errores.direccion?.let { Text(it) }
                                ?: when {
                                    ubicacionCargando -> Text("Buscando ubicación actual…")
                                    mensajeUbicacion != null -> Text(mensajeUbicacion!!)
                                    else -> null
                                }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    HorizontalDivider()

                    Text(
                        text = "Cambiar contraseña (opcional)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PerfilAzul
                    )

                    OutlinedTextField(
                        value = claveActualEdit,
                        onValueChange = { claveActualEdit = it },
                        label = { Text("Contraseña actual") },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = perfilEstado.errores.claveActual != null,
                        supportingText = { perfilEstado.errores.claveActual?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = nuevaClaveEdit,
                        onValueChange = { nuevaClaveEdit = it },
                        label = { Text("Nueva contraseña") },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = perfilEstado.errores.nuevaClave != null,
                        supportingText = { perfilEstado.errores.nuevaClave?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            usuarioViewModel.actualizarPerfil(
                                nombre = nombreEdit,
                                correo = correoEdit,
                                direccion = direccionEdit,
                                claveActual = claveActualEdit,
                                nuevaClave = nuevaClaveEdit
                            )
                        },
                        enabled = !perfilEstado.cargando,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PerfilVerde)
                    ) {
                        if (perfilEstado.cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Guardando...")
                        } else {
                            Text("Guardar cambios", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                AnimatedVisibility(
                    visible = perfilEstado.mensajeExito != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    perfilEstado.mensajeExito?.let {
                        Text(it, color = Color(0xFF17694D), fontSize = 13.sp)
                    }
                }

                AnimatedVisibility(
                    visible = perfilEstado.errorGeneral != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    perfilEstado.errorGeneral?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            }
        }

        if (usuarioActual?.rol == RolUsuario.DONANTE) Button(
            onClick = onMisColaboracionesClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = PerfilAzul)
        ) {
            Text(
                when (usuarioActual?.rol) {
                    RolUsuario.DONANTE -> "♡ Mis colaboraciones"
                    RolUsuario.ENCARGADO_EMPRESA -> "♡ Solicitudes asignadas a mi empresa"
                    else -> "♡ Mis colaboraciones"
                }
            )
        }

        if (usuarioActual?.rol == RolUsuario.ENCARGADO_EMPRESA) {
            Button(
                onClick = onGestionSolicitudesClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PerfilVerde)
            ) { Text("Ver colaboraciones asignadas y gestionar contactos") }
        }

        if (usuarioActual?.rol?.puedeGestionarSolicitudes() == true) {
            Button(
                onClick = onGestionSolicitudesClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PerfilVerde)
            ) {
                Text("📋 Gestionar solicitudes (Coordinación)")
            }
        }

        if (usuarioActual?.rol?.puedeAdministrarUsuarios() == true) {
            Button(
                onClick = onAdminUsuariosClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF245B91))
            ) {
                Text("🛡️ Administrar usuarios y roles")
            }
        }

        Button(
            onClick = onVolverInicio,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Volver al inicio")
        }

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }
    }
}
