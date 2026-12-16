package com.chapuza.chapuzappandroid.features.profile.data

import com.chapuza.chapuzappandroid.core.data.remote.ChapuzappApi
import com.chapuza.chapuzappandroid.core.data.remote.UsersApi
import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto
import javax.inject.Inject

class ProfileRepository @Inject constructor(
    // TODO Añadir un datasource
    private val api: ChapuzappApi,
) : IProfileRepository {
    override suspend fun getMe(): Result<UsuarioDto> =
        try {
            Result.success(api.getMe())
        } catch (e: Exception) {
            Result.failure(e)
        }
}