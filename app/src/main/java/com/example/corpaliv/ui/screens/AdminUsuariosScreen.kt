package com.example.corpaliv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpaliv.model.RolUsuario
import com.example.corpaliv.model.UsuarioResponse
import com.example.corpaliv.ui.viewmodel.UsuarioViewModel

@Composable
fun AdminUsuariosScreen(
    usuarioViewModel: UsuarioViewModel,
    onVolverClick: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val usuarioActual by usuarioViewModel.usuarioActual.collectAsState()
    val adminEstado by usuarioViewModel.adminEstado.collectAsState()
    var usuarioEditar by remember { mutableStateOf<UsuarioResponse?>(null) }
    var usuarioEliminar by remember { mutableStateOf<UsuarioResponse?>(null) }
    var correoInvitado by remember { mutableStateOf("") }
    var rolInvitacion by remember { mutableStateOf(RolUsuario.ENCARGADO_EMPRESA) }

    val esAdmin = usuarioActual?.rol?.puedeAdministrarUsuarios() == true

    LaunchedEffect(esAdmin) {
        if (esAdmin) {
            usuarioViewModel.cargarUsuariosAdmin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FA))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Administración de usuarios",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF102C50)
        )

        if (!esAdmin) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Acceso restringido",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text("Solo los usuarios con rol Administrador pueden acceder a este panel.")
                }
            }
        } else {
            adminEstado.mensaje?.let {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEAF6F0)
                ) {
                    Text(it, modifier = Modifier.padding(12.dp), color = Color(0xFF17694D), fontSize = 13.sp)
                }
            }

            adminEstado.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            Text("Invita al equipo CORPALIV. El nombre y los datos del perfil los completará la persona al activar su cuenta.", fontSize = 13.sp)
            OutlinedTextField(correoInvitado, { correoInvitado = it }, label = { Text("Correo de invitación") }, modifier = Modifier.fillMaxWidth())
            Text("Rol para invitar", fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(RolUsuario.ENCARGADO_EMPRESA, RolUsuario.COORDINADOR, RolUsuario.ADMIN).forEach { rol ->
                    FilterChip(selected = rolInvitacion == rol, onClick = { rolInvitacion = rol }, label = { Text(rol.etiqueta, fontSize = 10.sp) })
                }
            }
            Button(
                enabled = correoInvitado.contains("@"),
                onClick = {
                    usuarioViewModel.invitarCuentaAdmin(correoInvitado, rolInvitacion)
                    correoInvitado = ""
                }, modifier = Modifier.fillMaxWidth()
            ) { Text("Generar invitación interna (48 horas)") }
            adminEstado.invitacion?.let { invitacion ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF6F0))) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Comparte este código de forma privada. Solo se muestra ahora.", fontWeight = FontWeight.Bold)
                        Text(invitacion.codigo.chunked(4).joinToString("-"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = {
                            clipboard.setText(AnnotatedString(invitacion.codigo.chunked(4).joinToString("-")))
                        }) { Text("Copiar código") }
                        Text("${invitacion.correo} · ${invitacion.rol} · vence ${invitacion.venceEn}", fontSize = 11.sp)
                    }
                }
            }

            if (adminEstado.cargando) {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    adminEstado.usuarios.forEach { usuario ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(usuario.nombre, fontWeight = FontWeight.Bold)
                                Text(usuario.correo, fontSize = 13.sp, color = Color(0xFF63738A))
                                Text("Rol actual: ${RolUsuario.desdeTexto(usuario.rol).etiqueta}", fontSize = 13.sp)
                                Text(
                                    text = if (usuario.activo) "Estado: Activa" else "Estado: Desactivada",
                                    fontSize = 12.sp,
                                    color = if (usuario.activo) Color(0xFF17694D) else MaterialTheme.colorScheme.error
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { usuarioEditar = usuario },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cambiar rol", fontSize = 12.sp)
                                    }

                                    if (usuario.id != usuarioActual?.id) {
                                        OutlinedButton(
                                            onClick = { usuarioEliminar = usuario },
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

        OutlinedButton(
            onClick = onVolverClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Volver al perfil")
        }
    }

    usuarioEditar?.let { u ->
        var rolElegido by remember(u) { mutableStateOf(RolUsuario.desdeTexto(u.rol)) }
        var activoElegido by remember(u) { mutableStateOf(u.activo) }

        AlertDialog(
            onDismissRequest = { usuarioEditar = null },
            title = { Text("Permisos de ${u.nombre}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RolUsuario.entries.forEach { rol ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            RadioButton(
                                selected = rolElegido == rol,
                                onClick = { rolElegido = rol }
                            )
                            Column {
                                Text(rol.etiqueta, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(rol.descripcion, fontSize = 11.sp, color = Color(0xFF63738A))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Cuenta activa")
                        Switch(checked = activoElegido, onCheckedChange = { activoElegido = it })
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        usuarioViewModel.cambiarRolUsuario(u.id, rolElegido, activoElegido)
                        usuarioEditar = null
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioEditar = null }) { Text("Cancelar") }
            }
        )
    }

    usuarioEliminar?.let { u ->
        AlertDialog(
            onDismissRequest = { usuarioEliminar = null },
            title = { Text("¿Eliminar usuario?") },
            text = { Text("Se eliminará la cuenta de ${u.correo} de forma permanente.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        usuarioViewModel.eliminarUsuarioAdmin(u.id)
                        usuarioEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

