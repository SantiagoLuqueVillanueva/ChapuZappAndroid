package com.chapuza.chapuzappandroid.features.chat.data.dto

data class ConversacionDto(
    val idConversacion: Int,
    val interlocutorId: Int,
    val nombre: String,
    val foto: String?,
    val noLeidos: Int,
    val ultimoMensaje: MensajeDto?,
)