package com.chapuza.chapuzappandroid.features.auth.data

import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto
import com.chapuza.chapuzappandroid.features.auth.data.local.IAuthLocalDataSource
import com.chapuza.chapuzappandroid.features.auth.data.remote.IAuthRemoteDataSource
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class AuthRepository @Inject constructor(
    private val remote: IAuthRemoteDataSource,
    private val local: IAuthLocalDataSource,
) : IAuthRepository {
    private val _user = MutableStateFlow<Result<UsuarioDto>>(Result.failure(UserIsNotLoggedInException()))

    override val user: Flow<Result<UsuarioDto>> = _user.asStateFlow()

    override suspend fun login(email: String, password: String) {
        remote.login(email, password)
        .onSuccess {response ->
            local.saveToken(response.token)
            _user.value = Result.success(response.usuario)
        }
        .onFailure { e ->
            _user.value = Result.failure(e)
        }
    }

    override suspend fun register(nombre: String, email: String, password: String): Result<UsuarioDto> {
        return remote.register(nombre, email, password)
    }

    override val isLoggedIn: Flow<Boolean> = local.token.map { it != null }

    override suspend fun logout() {
        local.clearToken()
        _user.value = Result.failure(UserIsNotLoggedInException())
    }
}