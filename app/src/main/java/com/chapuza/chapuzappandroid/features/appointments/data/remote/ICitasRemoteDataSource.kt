package com.chapuza.chapuzappandroid.features.appointments.data.remote

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto

interface ICitasRemoteDataSource {
    suspend fun getMisCitas(tipo: String? = null): Result<List<CitaDetalleDto>>
    suspend fun cancelarCita(idCita: Int): Result<CitaDto>
}
