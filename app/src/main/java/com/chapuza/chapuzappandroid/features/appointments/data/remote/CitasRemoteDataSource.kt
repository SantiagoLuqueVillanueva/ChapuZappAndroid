package com.chapuza.chapuzappandroid.features.appointments.data.remote

import com.chapuza.chapuzappandroid.core.data.remote.ChapuzappApi
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto
import javax.inject.Inject

class CitasRemoteDataSource @Inject constructor(
    private val api: ChapuzappApi,
) : ICitasRemoteDataSource {

    override suspend fun getMisCitas(tipo: String?): Result<List<CitaDetalleDto>> =
        try {
            Result.success(api.getMisCitas(tipo))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun cancelarCita(idCita: Int): Result<CitaDto> =
        try {
            Result.success(api.cancelarCita(idCita))
        } catch (e: Exception) {
            Result.failure(e)
        }
}
