package com.chapuza.chapuzappandroid.features.auth.data

import com.chapuza.chapuzappandroid.core.data.local.TokenStore
import com.chapuza.chapuzappandroid.features.auth.data.AuthApi
import com.chapuza.chapuzappandroid.features.auth.data.dto.LoginRequest
import com.chapuza.chapuzappandroid.features.auth.data.dto.RegisterRequest
import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto
import com.chapuza.chapuzappandroid.features.auth.data.remote.IAuthRemoteDataSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

class AuthRepository @Inject constructor(private val remote: IAuthRemoteDataSource): IAuthRepository {
    override val user: Flow<Result<UsuarioDto>> = remote.user

    override suspend fun login(email: String, password: String){
        remote.login(email,password)
    }

    override suspend fun register(nombre: String, email: String, password: String): Result<UsuarioDto> {
        return remote.register(
            nombre = nombre,
            email = email,
            password = password,
        )
    }
}