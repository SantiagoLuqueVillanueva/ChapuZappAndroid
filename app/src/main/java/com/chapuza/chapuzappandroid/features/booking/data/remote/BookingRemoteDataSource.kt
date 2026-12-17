package com.chapuza.chapuzappandroid.features.booking.data.remote

import com.chapuza.chapuzappandroid.core.data.remote.ChapuzappApi
import com.chapuza.chapuzappandroid.features.booking.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.booking.data.dto.NuevaCitaRequest
import com.chapuza.chapuzappandroid.features.booking.data.dto.ProfesionalReservaDto
import javax.inject.Inject

class BookingRemoteDataSource @Inject constructor(
    private val api: ChapuzappApi,
) : IBookingRemoteDataSource {

    override suspend fun getProfesional(id: Int): Result<ProfesionalReservaDto> {
        val response = api.getProfesional(id)
        if (response.isSuccessful)
            return Result.success(response.body()!!)
        else
            // TODO Crear excepcion
            return Result.failure(RuntimeException())
    }

    override suspend fun getDisponibilidad(profesionalId: Int, fecha: String): Result<DisponibilidadDto> =
        // Esto queda mas limpio con RunCatching
        try {
            Result.success(api.getDisponibilidad(profesionalId, fecha))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun crearCita(profesionalId: Int, servicioId: Int, inicio: String): Result<CitaDto> =
        try {
            Result.success(api.crearCita(NuevaCitaRequest(profesionalId, servicioId, inicio)))
        } catch (e: Exception) {
            Result.failure(e)
        }
}
