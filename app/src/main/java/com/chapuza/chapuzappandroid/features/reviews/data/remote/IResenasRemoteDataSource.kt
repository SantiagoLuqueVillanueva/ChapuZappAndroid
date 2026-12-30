package com.chapuza.chapuzappandroid.features.reviews.data.remote

import com.chapuza.chapuzappandroid.features.reviews.data.dto.CrearResenaRequest
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenaDto
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenasResponseDto

interface IResenasRemoteDataSource {
    suspend fun getResenas(profesionalId: Int, page: Int, limit: Int): Result<ResenasResponseDto>
    suspend fun crearResena(citaId: Int, request: CrearResenaRequest): Result<ResenaDto>
}
