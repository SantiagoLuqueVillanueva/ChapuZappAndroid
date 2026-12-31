package com.chapuza.chapuzappandroid.features.reviews.data

import com.chapuza.chapuzappandroid.features.reviews.data.dto.CrearResenaRequest
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenaDto
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenasResponseDto

interface IResenasRepository {
    suspend fun getResenas(profesionalId: Int, page: Int): Result<ResenasResponseDto>
    suspend fun tieneResena(profesionalId: Int, citaId: Int): Result<Boolean>
    suspend fun crearResena(citaId: Int, request: CrearResenaRequest): Result<ResenaDto>
}
