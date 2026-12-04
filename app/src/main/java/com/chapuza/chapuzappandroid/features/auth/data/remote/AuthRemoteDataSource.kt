package com.chapuza.chapuzappandroid.features.auth.data.remote

import com.chapuza.chapuzappandroid.core.data.local.TokenStore
import com.chapuza.chapuzappandroid.features.auth.data.AuthApi
import com.chapuza.chapuzappandroid.features.auth.data.dto.LoginRequest
import com.chapuza.chapuzappandroid.features.auth.data.dto.RegisterRequest
import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(private val api: AuthApi, private val tokenStore: TokenStore): IAuthRemoteDataSource {


    private val _user: MutableStateFlow<Result<UsuarioDto>> = MutableStateFlow(Result.failure(UserIsNotLoggedInException()))

    override val user: Flow<Result<UsuarioDto>> = _user.asStateFlow()

    override suspend fun login(
        email: String,
        password: String
    )//Result<UsuarioDto> {
    {

        try {
            val response = api.login(LoginRequest(email, password))
            // TODO QUITAR LO LOCAL DE LO REMOTE!!!!!
            tokenStore.saveToken(response.token)
            _user.value = Result.success(response.usuario.usuario)
            //Result.success(response.usuario.usuario)

        } catch (_: Exception) {
           _user.value =  Result.failure(UserIsNotLoggedInException())
        }
    }

    override suspend fun register(nombre: String, email: String, password: String): Result<UsuarioDto> {
        return try {
            val usuario = api.register(RegisterRequest(nombre, email, password, rol = "CLIENTE"))
            Result.success(usuario)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}