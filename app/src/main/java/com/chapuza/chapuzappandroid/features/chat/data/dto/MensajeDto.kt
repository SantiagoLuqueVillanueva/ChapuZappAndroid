package com.chapuza.chapuzappandroid.features.chat.data.dto

data class MensajeDto(
    val idMensaje: Int,
    val conversacionId: Int = 0,
    val emisorId: Int,
    val texto: String,
    val leido: Boolean = false,
    val creadoEn: String,
)