package com.example.corpaliv.model

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val direccion: String,
    val rol: String = RolUsuario.DONANTE.name
)
