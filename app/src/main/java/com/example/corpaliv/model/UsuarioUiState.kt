package com.example.corpaliv.model

data class UsuarioUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val direccion: String = "",
    val rolSeleccionado: RolUsuario = RolUsuario.DONANTE
)
