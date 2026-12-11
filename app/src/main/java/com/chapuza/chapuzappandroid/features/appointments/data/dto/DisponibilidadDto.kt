package com.chapuza.chapuzappandroid.features.appointments.data.dto

data class FranjaDto(
    val inicio: String,
    val fin: String,
)

data class DisponibilidadDto(
    val profesionalId: Int,
    val fecha: String,
    val franjas: List<FranjaDto>,
)
