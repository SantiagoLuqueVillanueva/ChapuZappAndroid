package com.chapuza.chapuzappandroid.features.booking.data

import com.chapuza.chapuzappandroid.features.booking.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.ProfesionalReservaDto

interface IBookingRepository {
    suspend fun getProfesional(id: Int): Result<ProfesionalReservaDto>
    suspend fun getDisponibilidad(profesionalId: Int, fecha: String): Result<DisponibilidadDto>
    suspend fun reservar(profesionalId: Int, servicioId: Int, inicio: String): Result<CitaDto>
}
