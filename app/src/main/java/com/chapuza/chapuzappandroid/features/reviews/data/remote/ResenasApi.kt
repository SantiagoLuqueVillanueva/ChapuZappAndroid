package com.chapuza.chapuzappandroid.features.reviews.data.remote

import com.chapuza.chapuzappandroid.features.reviews.data.dto.CrearResenaRequest
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenaDto
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenasResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ResenasApi {
    @GET("api/profesionales/{id}/resenas")
    suspend fun getResenas(
        @Path("id") profesionalId: Int,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): ResenasResponseDto

    @POST("api/citas/{citaId}/resena")
    suspend fun crearResena(
        @Path("citaId") citaId: Int,
        @Body request: CrearResenaRequest,
    ): ResenaDto
}
