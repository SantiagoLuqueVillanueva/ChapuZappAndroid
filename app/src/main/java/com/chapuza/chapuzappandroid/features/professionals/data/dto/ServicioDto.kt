package com.chapuza.chapuzappandroid.features.professionals.data.dto

data class ServicioDto(
    val idServicio: Int,
    val nombre: String,
    val descripcion: String? = null,
    val precio: Double,
    val duracionMin: Int,
)
