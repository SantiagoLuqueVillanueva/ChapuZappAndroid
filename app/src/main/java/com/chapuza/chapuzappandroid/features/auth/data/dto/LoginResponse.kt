package com.chapuza.chapuzappandroid.features.auth.data.dto

data class LoginResponse(
    val usuario: UsuarioDto,
    val token: String,
)