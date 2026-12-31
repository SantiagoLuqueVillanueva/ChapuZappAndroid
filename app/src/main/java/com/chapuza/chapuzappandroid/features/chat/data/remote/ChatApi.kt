package com.chapuza.chapuzappandroid.features.chat.data.remote

import com.chapuza.chapuzappandroid.features.chat.data.dto.ConversacionDto
import com.chapuza.chapuzappandroid.features.chat.data.dto.EnviarMensajeRequest
import com.chapuza.chapuzappandroid.features.chat.data.dto.MensajeDto
import com.chapuza.chapuzappandroid.features.chat.data.dto.MensajesPageDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatApi {
    @GET("api/conversaciones")
    suspend fun getConversaciones(): List<ConversacionDto>

    @GET("api/conversaciones/{id}/mensajes")
    suspend fun getMensajes(
        @Path("id") id: Int,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
    ): MensajesPageDto

    @POST("api/conversaciones/{id}/mensajes")
    suspend fun enviarMensaje(
        @Path("id") id: Int,
        @Body body: EnviarMensajeRequest,
    ): MensajeDto

    @PATCH("api/conversaciones/{id}/leidos")
    suspend fun marcarLeidos(@Path("id") id: Int): Response<Unit>
}