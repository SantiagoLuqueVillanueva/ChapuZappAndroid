package com.chapuza.chapuzappandroid.features.appointments.data.remote

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.NuevaCitaRequest
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ProfesionalReservaDto
import javax.inject.Inject

class CitasRemoteDataSource @Inject constructor(
    private val api: CitasApi,
) : ICitasRemoteDataSource {

    override suspend fun getMisCitas(tipo: String?): Result<List<CitaDetalleDto>> =
        try {
            Result.success(api.getMisCitas(tipo))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun getDisponibilidad(profesionalId: Int, fecha: String): Result<DisponibilidadDto> =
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

    override suspend fun cancelarCita(idCita: Int): Result<CitaDto> =
        try {
            Result.success(api.cancelarCita(idCita))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun getProfesional(id: Int): Result<ProfesionalReservaDto> =
        try {
            Result.success(api.getProfesional(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
}
