package com.chapuza.chapuzappandroid.features.professionals.data.remote

import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDetalleDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalesResponseDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.SectorDto
import javax.inject.Inject

class ProfessionalsRemoteDataSource @Inject constructor(
    private val api: ProfessionalsApi,
) : IProfessionalsRemoteDataSource {

    override suspend fun getProfessionals(
        query: String?,
        sector: String?,
        precioMax: Int?,
        valoracionMin: Double?,
        page: Int,
        limit: Int,
    ): Result<ProfesionalesResponseDto> =
        try {
            Result.success(
                api.getProfessionals(
                    query = query?.takeIf { it.isNotBlank() },
                    sector = sector?.takeIf { it.isNotBlank() },
                    precioMax = precioMax,
                    valoracionMin = valoracionMin,
                    page = page,
                    limit = limit,
                ),
            )
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun getProfessionalById(id: Int): Result<ProfesionalDetalleDto> =
        try {
            Result.success(api.getProfessionalById(id))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun getSectors(): Result<List<SectorDto>> =
        try {
            Result.success(api.getSectors())
        } catch (e: Exception) {
            Result.failure(e)
        }
}
