package com.chapuza.chapuzappandroid.features.reviews.data.dto

import com.chapuza.chapuzappandroid.features.professionals.data.dto.PaginationDto

data class ResenaDto(
    val idResena: Int,
    val citaId: Int,
    val clienteId: Int,
    val profesionalId: Int,
    val puntuacion: Int,
    val comentario: String?,
    val creadoEn: String,
)

data class ResenasResponseDto(
    val data: List<ResenaDto>,
    val pagination: PaginationDto,
)

data class CrearResenaRequest(
    val puntuacion: Int,
    val comentario: String?,
)
