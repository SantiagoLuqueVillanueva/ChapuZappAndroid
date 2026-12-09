package com.chapuza.chapuzappandroid.features.auth.data.dto

data class LoginResponse(
    val usuario: UsuarioWrapperDto,
    val token: String,
)