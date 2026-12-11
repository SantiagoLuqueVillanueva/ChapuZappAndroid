package com.chapuza.chapuzappandroid.features.professionals.data.dto

data class PaginationDto(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int,
)

data class ProfesionalesResponseDto(
    val data: List<ProfesionalDto>,
    val pagination: PaginationDto,
)
