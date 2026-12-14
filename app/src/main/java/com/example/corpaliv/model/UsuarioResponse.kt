package com.example.corpaliv.model

data class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val direccion: String,
    val rol: String = RolUsuario.DONANTE.name,
    val activo: Boolean = true,
    val token: String? = null,
    val empresaId: Long? = null,
    val empresaNombre: String? = null
)
