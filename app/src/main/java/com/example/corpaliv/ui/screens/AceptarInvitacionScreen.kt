package com.example.corpaliv.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.corpaliv.ui.viewmodel.UsuarioViewModel

@Composable
fun AceptarInvitacionScreen(viewModel: UsuarioViewModel, onAceptada: () -> Unit, onVolver: () -> Unit) {
    var codigo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    val estado by viewModel.authEstado.collectAsState()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Activar cuenta interna", style = MaterialTheme.typography.headlineSmall)
        Text("Pega el código de 8 caracteres que te envió un administrador. Vence a las 48 horas.")
        OutlinedTextField(codigo, { codigo = it.uppercase().filter { c -> c.isLetterOrDigit() || c == '-' || c.isWhitespace() } }, label = { Text("Código de invitación") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre completo") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(clave, { clave = it }, label = { Text("Contraseña (mínimo 6 caracteres)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        OutlinedTextField(direccion, { direccion = it }, label = { Text("Dirección") }, modifier = Modifier.fillMaxWidth())
        estado.errorGeneral?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            enabled = !estado.cargando && codigo.isNotBlank() && nombre.isNotBlank() && clave.length >= 6 && direccion.length >= 5,
            onClick = { viewModel.aceptarInvitacion(codigo, nombre, clave, direccion) { if (it) onAceptada() } },
            modifier = Modifier.fillMaxWidth()
        ) { if (estado.cargando) CircularProgressIndicator(Modifier.size(20.dp)) else Text("Activar cuenta") }
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver al inicio de sesión") }
    }
}
