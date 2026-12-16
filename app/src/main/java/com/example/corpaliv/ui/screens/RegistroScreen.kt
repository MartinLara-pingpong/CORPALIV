package com.example.corpaliv.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpaliv.model.RolUsuario
import com.example.corpaliv.ui.components.rememberObtenerUbicacion
import com.example.corpaliv.ui.viewmodel.UsuarioViewModel

private val RegistroAzul = Color(0xFF102C50)
private val RegistroVerde = Color(0xFF35A879)
private val RegistroFondo = Color(0xFFF3F6FA)
private val RegistroGris = Color(0xFF63738A)
private val RegistroError = Color(0xFFB3261E)

@Composable
fun RegistroScreen(
    onRegistroClick: () -> Unit,
    onVolverInicio: () -> Unit,
    usuarioViewModel: UsuarioViewModel
) {
    val uiState by usuarioViewModel.uiState.collectAsState()
    val errores by usuarioViewModel.errores.collectAsState()
    val authEstado by usuarioViewModel.authEstado.collectAsState()
    var mensajeUbicacion by remember { mutableStateOf<String?>(null) }
    var ubicacionCargando by remember { mutableStateOf(false) }

    val obtenerUbicacion = rememberObtenerUbicacion(
        onUbicacionObtenida = { direccionDetectada ->
            usuarioViewModel.actualizarDireccion(direccionDetectada)
            mensajeUbicacion = "Dirección completada desde tu ubicación."
        },
        onPermisoDenegado = {
            mensajeUbicacion = "Permiso de ubicación denegado. Puedes ingresar tu dirección manualmente."
        },
        onError = { msg ->
            mensajeUbicacion = msg
        },
        onCargando = { ubicacionCargando = it }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RegistroFondo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .background(RegistroAzul, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "C",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Únete a CORPALIV",
            color = RegistroAzul,
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Crea tu cuenta y forma parte de una sociedad más inclusiva.",
            color = RegistroGris,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(
                text = "Crear cuenta",
                color = RegistroAzul,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Completa tus datos y elige cómo participas.",
                color = RegistroGris,
                fontSize = 13.sp
            )

            OutlinedTextField(
                value = uiState.nombre,
                onValueChange = usuarioViewModel::actualizarNombre,
                label = { Text("Nombre completo") },
                isError = errores.nombre != null,
                trailingIcon = {
                    if (errores.nombre != null) {
                        Icon(Icons.Default.Warning, "Error en el nombre", tint = RegistroError)
                    }
                },
                supportingText = { errores.nombre?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.correo,
                onValueChange = usuarioViewModel::actualizarCorreo,
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = errores.correo != null,
                trailingIcon = {
                    if (errores.correo != null) {
                        Icon(Icons.Default.Warning, "Error en el correo", tint = RegistroError)
                    }
                },
                supportingText = { errores.correo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.clave,
                onValueChange = usuarioViewModel::actualizarClave,
                label = { Text("Contraseña (mín. 6, letra y número)") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = errores.clave != null,
                trailingIcon = {
                    if (errores.clave != null) {
                        Icon(Icons.Default.Warning, "Error en la contraseña", tint = RegistroError)
                    }
                },
                supportingText = { errores.clave?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = uiState.direccion,
                onValueChange = usuarioViewModel::actualizarDireccion,
                label = { Text("Dirección") },
                isError = errores.direccion != null,
                trailingIcon = {
                    IconButton(
                        onClick = { obtenerUbicacion() },
                        enabled = !ubicacionCargando
                    ) {
                        if (ubicacionCargando) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Usar ubicación actual",
                                tint = RegistroAzul
                            )
                        }
                    }
                },
                supportingText = {
                    errores.direccion?.let { Text(it) }
                        ?: when {
                            ubicacionCargando -> Text("Buscando ubicación actual…")
                            mensajeUbicacion != null -> Text(mensajeUbicacion!!)
                            else -> null
                        }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            AnimatedVisibility(
                visible = authEstado.errorGeneral != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                authEstado.errorGeneral?.let {
                    Text(text = it, color = RegistroError, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    usuarioViewModel.registrarCuenta { registrada ->
                        if (registrada) {
                            onRegistroClick()
                        }
                    }
                },
                enabled = !authEstado.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RegistroVerde,
                    contentColor = Color.White
                )
            ) {
                if (authEstado.cargando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Creando cuenta...")
                } else {
                    Text(
                        text = "Crear mi cuenta",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            Text(
                text = "Tus datos se utilizarán para gestionar tu cuenta.",
                color = RegistroGris,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onVolverInicio) {
            Text(
                text = "← Volver al inicio",
                color = RegistroAzul,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
