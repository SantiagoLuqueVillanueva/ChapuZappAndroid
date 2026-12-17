package com.chapuza.chapuzappandroid.features.booking.data.remote

import com.chapuza.chapuzappandroid.features.booking.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.ProfesionalReservaDto

interface IBookingRemoteDataSource {
    suspend fun getProfesional(id: Int): Result<ProfesionalReservaDto>
    suspend fun getDisponibilidad(profesionalId: Int, fecha: String): Result<DisponibilidadDto>
    suspend fun crearCita(profesionalId: Int, servicioId: Int, inicio: String): Result<CitaDto>
}
