package com.chapuza.chapuzappandroid.features.appointments.data

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ProfesionalReservaDto

interface ICitasRepository {
    suspend fun getMisCitas(tipo: String? = null): Result<List<CitaDetalleDto>>
    suspend fun getDisponibilidad(profesionalId: Int, fecha: String): Result<DisponibilidadDto>
    suspend fun reservar(profesionalId: Int, servicioId: Int, inicio: String): Result<CitaDto>
    suspend fun cancelar(idCita: Int): Result<CitaDto>

    suspend fun getProfesional(id: Int): Result<ProfesionalReservaDto>
}