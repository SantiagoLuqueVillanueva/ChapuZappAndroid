package com.chapuza.chapuzappandroid.features.professionals.data

import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDetalleDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalesResponseDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.SectorDto
import com.chapuza.chapuzappandroid.features.professionals.data.remote.IProfessionalsRemoteDataSource
import javax.inject.Inject

class ProfessionalsRepository @Inject constructor(
    private val remote: IProfessionalsRemoteDataSource,
) : IProfessionalsRepository {

    override suspend fun getProfessionals(
        query: String?,
        sector: String?,
        precioMax: Int?,
        valoracionMin: Double?,
        page: Int,
        limit: Int,
    ): Result<ProfesionalesResponseDto> =
        remote.getProfessionals(
            query = query,
            sector = sector,
            precioMax = precioMax,
            valoracionMin = valoracionMin,
            page = page,
            limit = limit,
        )

    override suspend fun getProfessionalById(id: Int): Result<ProfesionalDetalleDto> =
        remote.getProfessionalById(id)

    override suspend fun getSectors(): Result<List<SectorDto>> =
        remote.getSectors()
}
