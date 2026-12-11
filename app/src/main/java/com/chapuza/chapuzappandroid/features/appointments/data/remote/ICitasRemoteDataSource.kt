package com.chapuza.chapuzappandroid.features.appointments.data.remote

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ProfesionalReservaDto

interface ICitasRemoteDataSource {
    suspend fun getMisCitas(tipo: String? = null): Result<List<CitaDetalleDto>>
    suspend fun getDisponibilidad(profesionalId: Int, fecha: String): Result<DisponibilidadDto>
    suspend fun crearCita(profesionalId: Int, servicioId: Int, inicio: String): Result<CitaDto>
    suspend fun cancelarCita(idCita: Int): Result<CitaDto>

    suspend fun getProfesional(id: Int): Result<ProfesionalReservaDto>
}