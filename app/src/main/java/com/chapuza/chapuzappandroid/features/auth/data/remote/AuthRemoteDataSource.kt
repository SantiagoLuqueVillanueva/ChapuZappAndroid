package com.chapuza.chapuzappandroid.features.auth.data.remote

import com.chapuza.chapuzappandroid.core.data.remote.ChapuzappApi
import com.chapuza.chapuzappandroid.features.auth.data.dto.LoginRequest
import com.chapuza.chapuzappandroid.features.auth.data.dto.LoginResponse
import com.chapuza.chapuzappandroid.features.auth.data.dto.RegisterRequest
import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    //private val api: AuthApi,
    private val api: ChapuzappApi,
) : IAuthRemoteDataSource {

    override suspend fun login(email: String, password: String): Result<LoginResponse> =
        try {
            Result.success(api.login(LoginRequest(email, password)))
        } catch (e: Exception) {
            Result.failure(e)
        }

    override suspend fun register(nombre: String, email: String, password: String): Result<UsuarioDto> =
        try {
            Result.success(api.register(RegisterRequest(nombre, email, password, rol = "CLIENTE")))
        } catch (e: Exception) {
            Result.failure(e)
        }
}

