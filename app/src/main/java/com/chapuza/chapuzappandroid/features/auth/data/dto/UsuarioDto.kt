package com.chapuza.chapuzappandroid.features.auth.data.dto

data class UsuarioDto(
    val idUsuario: Int,
    val nombre: String,
    val email: String,
    val rol: String,
    val creadoEn: String,
    val telefono: String? = null,
    val ciudad: String? = null,
    val foto: String? = null,
)