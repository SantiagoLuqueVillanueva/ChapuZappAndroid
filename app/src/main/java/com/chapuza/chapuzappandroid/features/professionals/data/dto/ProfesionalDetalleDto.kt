package com.chapuza.chapuzappandroid.features.professionals.data.dto

data class ProfesionalDetalleDto(
    val idProfesional: Int,
    val nombre: String,
    val telefono: String? = null,
    val ciudad: String? = null,
    val foto: String? = null,
    val sector: SectorDto,
    val descripcion: String? = null,
    val direccion: String? = null,
    val valoracionMedia: Double = 0.0,
    val creadoEn: String? = null,
    val servicios: List<ServicioDto> = emptyList(),
    val horarios: List<HorarioDto> = emptyList(),
)
