package com.chapuza.chapuzappandroid.features.chat.data.remote

import com.chapuza.chapuzappandroid.core.data.remote.ChapuzappApi
import com.chapuza.chapuzappandroid.features.chat.data.dto.ConversacionDto
import com.chapuza.chapuzappandroid.features.chat.data.dto.EnviarMensajeRequest
import com.chapuza.chapuzappandroid.features.chat.data.dto.MensajeDto
import retrofit2.HttpException
import javax.inject.Inject

class ChatRemoteDataSource @Inject constructor(
    private val api: ChapuzappApi,
) : IChatRemoteDataSource {

    override suspend fun getConversaciones(): Result<List<ConversacionDto>> =
        try {
            Result.success(api.getConversaciones())
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun getMensajes(idConversacion: Int): Result<List<MensajeDto>> =
        try {
            Result.success(api.getMensajes(idConversacion).data)
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun enviarMensaje(idConversacion: Int, texto: String): Result<MensajeDto> =
        try {
            Result.success(api.enviarMensaje(idConversacion, EnviarMensajeRequest(texto)))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun marcarLeidos(idConversacion: Int): Result<Unit> =
        try {
            val response = api.marcarLeidos(idConversacion)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(HttpException(response))
        } catch (e: Exception) {
            Result.failure(e)
        }
}