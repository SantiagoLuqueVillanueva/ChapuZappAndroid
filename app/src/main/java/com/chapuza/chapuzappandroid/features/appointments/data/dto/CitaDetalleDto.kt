package com.chapuza.chapuzappandroid.features.appointments.data.dto

data class CitaDetalleDto(
    val idCita: Int,
    val inicio: String,
    val fin: String,
    val estado: String,
    val servicio: ServicioCitaDto,
    val profesional: ProfesionalCitaDto,
)

data class ServicioCitaDto(
    val idServicio: Int,
    val nombre: String,
    val precio: Double,
)

data class ProfesionalCitaDto(
    val idProfesional: Int,
    val nombre: String,
    val direccion: String? = null,
)
