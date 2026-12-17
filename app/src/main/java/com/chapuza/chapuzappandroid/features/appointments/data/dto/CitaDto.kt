package com.chapuza.chapuzappandroid.features.appointments.data.dto

data class CitaDto(
    val idCita: Int,
    val clienteId: Int,
    val profesionalId: Int,
    val servicioId: Int,
    val inicio: String,
    val fin: String,
    val estado: String,
    val creadoEn: String,
)