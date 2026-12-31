package com.chapuza.chapuzappandroid.features.reviews.data

import com.chapuza.chapuzappandroid.features.reviews.data.dto.CrearResenaRequest
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenaDto
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenasResponseDto
import com.chapuza.chapuzappandroid.features.reviews.data.remote.IResenasRemoteDataSource
import javax.inject.Inject

class ResenasRepository @Inject constructor(
    private val remote: IResenasRemoteDataSource,
) : IResenasRepository {
    override suspend fun getResenas(profesionalId: Int, page: Int): Result<ResenasResponseDto> =
        remote.getResenas(profesionalId, page, limit = 10)

    // /citas/mias no incluye la reseña. Solo consultamos al abrir la valoración.
    override suspend fun tieneResena(profesionalId: Int, citaId: Int): Result<Boolean> {
        var page = 1
        do {
            val result = remote.getResenas(profesionalId, page, limit = 50)
                .getOrElse { return Result.failure(it) }
            if (result.data.any { it.citaId == citaId }) return Result.success(true)
            page++
        } while (page <= result.pagination.totalPages)
        return Result.success(false)
    }

    override suspend fun crearResena(citaId: Int, request: CrearResenaRequest): Result<ResenaDto> =
        remote.crearResena(citaId, request)
}
