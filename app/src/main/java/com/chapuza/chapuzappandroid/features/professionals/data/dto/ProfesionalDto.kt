package com.chapuza.chapuzappandroid.features.professionals.data.dto

data class ProfesionalDto(
    val idProfesional: Int,
    val nombre: String,
    val ciudad: String? = null,
    val foto: String? = null,
    val sector: SectorDto,
    val descripcion: String? = null,
    val direccion: String? = null,
    val valoracionMedia: Double = 0.0,
    val servicios: List<ServicioDto> = emptyList(),
)
