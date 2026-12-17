package com.chapuza.chapuzappandroid.features.appointments.data

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.appointments.data.remote.ICitasRemoteDataSource
import javax.inject.Inject

class CitasRepository @Inject constructor(
    private val remote: ICitasRemoteDataSource,
) : ICitasRepository {

    override suspend fun getMisCitas(tipo: String?): Result<List<CitaDetalleDto>> =
        remote.getMisCitas(tipo)

    override suspend fun cancelar(idCita: Int): Result<CitaDto> =
        remote.cancelarCita(idCita)
}
