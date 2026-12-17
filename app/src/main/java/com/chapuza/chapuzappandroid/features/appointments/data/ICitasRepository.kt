package com.chapuza.chapuzappandroid.features.appointments.data

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto

interface ICitasRepository {
    suspend fun getMisCitas(tipo: String? = null): Result<List<CitaDetalleDto>>
    suspend fun cancelar(idCita: Int): Result<CitaDto>
}
