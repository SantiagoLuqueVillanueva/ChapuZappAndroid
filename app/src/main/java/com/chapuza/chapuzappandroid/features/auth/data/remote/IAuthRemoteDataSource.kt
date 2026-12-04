package com.chapuza.chapuzappandroid.features.auth.data.remote

import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto
import kotlinx.coroutines.flow.Flow

interface IAuthRemoteDataSource {
    val user: Flow<Result<UsuarioDto>>

    suspend fun login(email: String, password: String)
    suspend fun register(nombre: String, email: String, password: String): Result<UsuarioDto>
}