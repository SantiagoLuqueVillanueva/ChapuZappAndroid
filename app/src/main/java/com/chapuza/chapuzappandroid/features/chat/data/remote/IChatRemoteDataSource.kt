package com.chapuza.chapuzappandroid.features.chat.data.remote

import com.chapuza.chapuzappandroid.features.chat.data.dto.ConversacionDto
import com.chapuza.chapuzappandroid.features.chat.data.dto.MensajeDto

interface IChatRemoteDataSource {
    suspend fun getConversaciones(): Result<List<ConversacionDto>>
    suspend fun getMensajes(idConversacion: Int): Result<List<MensajeDto>>
    suspend fun enviarMensaje(idConversacion: Int, texto: String): Result<MensajeDto>
    suspend fun marcarLeidos(idConversacion: Int): Result<Unit>
}