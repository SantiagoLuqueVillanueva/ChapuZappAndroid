package com.chapuza.chapuzappandroid.features.chat.data

import com.chapuza.chapuzappandroid.features.chat.data.dto.ConversacionDto
import com.chapuza.chapuzappandroid.features.chat.data.dto.MensajeDto
import com.chapuza.chapuzappandroid.features.chat.data.remote.IChatRemoteDataSource
import javax.inject.Inject

class ChatRepository @Inject constructor(
    private val remote: IChatRemoteDataSource,
) : IChatRepository {

    override suspend fun getConversaciones() = remote.getConversaciones()

    override suspend fun getMensajes(idConversacion: Int) = remote.getMensajes(idConversacion)

    override suspend fun enviarMensaje(idConversacion: Int, texto: String) =
        remote.enviarMensaje(idConversacion, texto.trim())

    override suspend fun marcarLeidos(idConversacion: Int) = remote.marcarLeidos(idConversacion)
}