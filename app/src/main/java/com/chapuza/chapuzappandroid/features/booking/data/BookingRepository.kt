package com.chapuza.chapuzappandroid.features.booking.data

import com.chapuza.chapuzappandroid.features.booking.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.ProfesionalReservaDto
import com.chapuza.chapuzappandroid.features.booking.data.remote.IBookingRemoteDataSource
import javax.inject.Inject

class BookingRepository @Inject constructor(
    private val remote: IBookingRemoteDataSource,
) : IBookingRepository {

    override suspend fun getProfesional(id: Int): Result<ProfesionalReservaDto> =
        remote.getProfesional(id)

    override suspend fun getDisponibilidad(profesionalId: Int, fecha: String): Result<DisponibilidadDto> =
        remote.getDisponibilidad(profesionalId, fecha)

    override suspend fun reservar(profesionalId: Int, servicioId: Int, inicio: String): Result<CitaDto> =
        remote.crearCita(profesionalId, servicioId, inicio)
}
