package com.chapuza.chapuzappandroid.features.appointments.data

import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDetalleDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.CitaDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.DisponibilidadDto
import com.chapuza.chapuzappandroid.features.appointments.data.dto.ProfesionalReservaDto
import com.chapuza.chapuzappandroid.features.appointments.data.remote.ICitasRemoteDataSource
import javax.inject.Inject

class CitasRepository @Inject constructor(
    private val remote: ICitasRemoteDataSource,
) : ICitasRepository {

    override suspend fun getMisCitas(tipo: String?): Result<List<CitaDetalleDto>> =
        remote.getMisCitas(tipo)

    override suspend fun getDisponibilidad(profesionalId: Int, fecha: String): Result<DisponibilidadDto> =
        remote.getDisponibilidad(profesionalId, fecha)

    override suspend fun reservar(profesionalId: Int, servicioId: Int, inicio: String): Result<CitaDto> =
        remote.crearCita(profesionalId, servicioId, inicio)

    override suspend fun cancelar(idCita: Int): Result<CitaDto> =
        remote.cancelarCita(idCita)

    override suspend fun getProfesional(id: Int): Result<ProfesionalReservaDto> =
        remote.getProfesional(id)
}
