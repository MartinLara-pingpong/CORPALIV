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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.corpaliv.ui.viewmodel.UsuarioViewModel

private val LoginAzul = Color(0xFF102C50)
private val LoginVerde = Color(0xFF35A879)
private val LoginFondo = Color(0xFFF3F6FA)
private val LoginGris = Color(0xFF63738A)
private val LoginError = Color(0xFFB3261E)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegistroClick: () -> Unit,
    onRecuperarClick: () -> Unit,
    onInvitacionClick: () -> Unit,
    onVolverInicio: () -> Unit,
    usuarioViewModel: UsuarioViewModel
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }

    val loginErrores by usuarioViewModel.loginErrores.collectAsState()
    val authEstado by usuarioViewModel.authEstado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginFondo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Column(
                modifier = Modifier
                    .size(66.dp)
                    .background(LoginAzul, RoundedCornerShape(20.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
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
                text = "Qué bueno verte",
                color = LoginAzul,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Accede a tu cuenta de CORPALIV",
                color = LoginGris,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Text(
                text = "Iniciar sesión",
                color = LoginAzul,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Introduce tus datos para continuar.",
                color = LoginGris,
                fontSize = 13.sp
            )

            OutlinedTextField(
                value = correo,
                onValueChange = {
                    correo = it
                    usuarioViewModel.limpiarErroresLogin()
                },
                label = { Text("Correo electrónico") },
                placeholder = { Text("nombre@correo.com") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = loginErrores.correo != null,
                supportingText = { loginErrores.correo?.let { Text(it) } },
                trailingIcon = {
                    if (loginErrores.correo != null) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error de correo",
                            tint = LoginError
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = clave,
                onValueChange = {
                    clave = it
                    usuarioViewModel.limpiarErroresLogin()
                },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = loginErrores.clave != null,
                supportingText = { loginErrores.clave?.let { Text(it) } },
                trailingIcon = {
                    if (loginErrores.clave != null) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error de contraseña",
                            tint = LoginError
                        )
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
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFDECEC)
                    ) {
                        Text(
                            text = it,
                            modifier = Modifier.padding(12.dp),
                            color = LoginError,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Button(
                onClick = {
                    usuarioViewModel.iniciarSesion(correo, clave) { valido ->
                        if (valido) onLoginSuccess()
                    }
                },
                enabled = !authEstado.cargando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LoginVerde,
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
                    Text("Comprobando...")
                } else {
                    Text(
                        text = "Entrar",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            TextButton(
                onClick = {
                    usuarioViewModel.reiniciarRecuperacion()
                    onRecuperarClick()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "¿Olvidaste tu contraseña?",
                    color = LoginAzul
                )
            }

            TextButton(
                onClick = onRegistroClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "¿No tienes cuenta? Regístrate",
                    color = LoginAzul
                )
            }

            TextButton(onClick = onInvitacionClick, modifier = Modifier.fillMaxWidth()) {
                Text("Tengo un código de invitación", color = LoginAzul)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = onVolverInicio) {
            Text(
                text = "← Volver al inicio",
                color = LoginAzul,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
