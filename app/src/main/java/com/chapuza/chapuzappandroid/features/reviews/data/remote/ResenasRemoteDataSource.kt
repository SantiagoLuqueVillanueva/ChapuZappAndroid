package com.chapuza.chapuzappandroid.features.reviews.data.remote

import com.chapuza.chapuzappandroid.core.data.remote.ChapuzappApi
import com.chapuza.chapuzappandroid.features.reviews.data.dto.CrearResenaRequest
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenaDto
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenasResponseDto
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class ResenasRemoteDataSource @Inject constructor(
    private val api: ChapuzappApi,
) : IResenasRemoteDataSource {
    override suspend fun getResenas(profesionalId: Int, page: Int, limit: Int): Result<ResenasResponseDto> =
        requestResult { api.getResenas(profesionalId, page, limit) }

    override suspend fun crearResena(citaId: Int, request: CrearResenaRequest): Result<ResenaDto> =
        requestResult { api.crearResena(citaId, request) }

    private inline fun <T> requestResult(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
}
