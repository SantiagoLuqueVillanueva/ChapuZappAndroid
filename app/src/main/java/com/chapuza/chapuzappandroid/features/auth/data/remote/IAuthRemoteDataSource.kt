package com.chapuza.chapuzappandroid.features.auth.data.remote

import com.chapuza.chapuzappandroid.features.auth.data.dto.LoginResponse
import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto

interface IAuthRemoteDataSource {
    suspend fun login(email: String, password: String): Result<LoginResponse>
    suspend fun register(nombre: String, email: String, password: String): Result<UsuarioDto>
}

