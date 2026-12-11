package com.chapuza.chapuzappandroid.features.appointments.data.dto

data class NuevaCitaRequest(
    val profesionalId: Int,
    val servicioId: Int,
    val inicio: String,
)