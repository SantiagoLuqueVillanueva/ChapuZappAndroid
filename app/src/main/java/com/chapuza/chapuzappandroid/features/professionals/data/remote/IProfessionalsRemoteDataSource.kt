package com.chapuza.chapuzappandroid.features.professionals.data.remote

import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDetalleDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalesResponseDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.SectorDto

interface IProfessionalsRemoteDataSource {
    suspend fun getProfessionals(
        query: String? = null,
        sector: String? = null,
        precioMax: Int? = null,
        valoracionMin: Double? = null,
        page: Int = 1,
        limit: Int = 10,
    ): Result<ProfesionalesResponseDto>

    suspend fun getProfessionalById(id: Int): Result<ProfesionalDetalleDto>

    suspend fun getSectors(): Result<List<SectorDto>>
}
