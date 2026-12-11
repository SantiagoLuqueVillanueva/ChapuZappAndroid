package com.chapuza.chapuzappandroid.features.appointments.data.dto

data class ProfesionalReservaDto(
    val idProfesional: Int,
    val nombre: String,
    val direccion: String? = null,
    val servicios: List<ServicioReservaDto> = emptyList(),
)

data class ServicioReservaDto(
    val idServicio: Int,
    val nombre: String,
    val precio: Double,
    val duracionMin: Int,
)