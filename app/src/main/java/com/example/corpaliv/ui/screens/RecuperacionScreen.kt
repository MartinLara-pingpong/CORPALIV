package com.example.corpaliv.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpaliv.ui.viewmodel.UsuarioViewModel

private val RecAzul = Color(0xFF102C50)
private val RecVerde = Color(0xFF35A879)
private val RecFondo = Color(0xFFF3F6FA)
private val RecGris = Color(0xFF63738A)

@Composable
fun RecuperacionScreen(
    usuarioViewModel: UsuarioViewModel,
    onVolverLogin: () -> Unit
) {
    val estado by usuarioViewModel.recuperacionEstado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RecFondo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Recuperar contraseña",
            color = RecAzul,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Verifica tu identidad y utiliza un código temporal válido por 15 minutos.",
            color = RecGris,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = estado.correo,
                onValueChange = usuarioViewModel::actualizarCorreoRecuperacion,
                label = { Text("Correo registrado") },
                enabled = !estado.pasoCodigoEnviado && !estado.recuperacionCompletada,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = estado.errores.correo != null,
                supportingText = { estado.errores.correo?.let { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            if (!estado.pasoCodigoEnviado) {
                OutlinedTextField(
                    value = estado.nombreVerificacion,
                    onValueChange = usuarioViewModel::actualizarNombreVerificacion,
                    label = { Text("Nombre completo registrado") },
                    placeholder = { Text("Para verificar tu identidad") },
                    isError = estado.errores.nombreVerificacion != null,
                    supportingText = { estado.errores.nombreVerificacion?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Button(
                    onClick = { usuarioViewModel.solicitarCodigoRecuperacion() },
                    enabled = !estado.cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RecAzul)
                ) {
                    if (estado.cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Solicitar código de recuperación", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (!estado.recuperacionCompletada) {
                OutlinedTextField(
                    value = estado.codigo,
                    onValueChange = usuarioViewModel::actualizarCodigoRecuperacion,
                    label = { Text("Código temporal (6 dígitos)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = estado.errores.codigo != null,
                    supportingText = { estado.errores.codigo?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = estado.nuevaClave,
                    onValueChange = usuarioViewModel::actualizarNuevaClaveRecuperacion,
                    label = { Text("Nueva contraseña") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = estado.errores.nuevaClave != null,
                    supportingText = { estado.errores.nuevaClave?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Button(
                    onClick = { usuarioViewModel.confirmarRecuperacion() },
                    enabled = !estado.cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RecVerde)
                ) {
                    if (estado.cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Restablecer contraseña", fontWeight = FontWeight.Bold)
                    }
                }
            }

            AnimatedVisibility(
                visible = estado.mensaje != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                estado.mensaje?.let {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEAF6F0)
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.padding(12.dp),
                            color = Color(0xFF17694D),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = estado.errorGeneral != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                estado.errorGeneral?.let {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFDECEC)
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        TextButton(onClick = onVolverLogin) {
            Text(
                text = "← Volver a iniciar sesión",
                color = RecAzul,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

