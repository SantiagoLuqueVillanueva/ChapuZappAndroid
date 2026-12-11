package com.chapuza.chapuzappandroid.features.profile.data

import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto

interface IProfileRepository {
    suspend fun getMe(): Result<UsuarioDto>
}