package com.chapuza.chapuzappandroid.features.auth.data.local

import com.chapuza.chapuzappandroid.core.data.local.TokenStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AuthLocalDataSource @Inject constructor(
    private val tokenStore: TokenStore,
) : IAuthLocalDataSource {

    override val token: Flow<String?> = tokenStore.token

    override suspend fun saveToken(token: String) {
        tokenStore.saveToken(token)
    }

    override suspend fun clearToken() {
        tokenStore.clearToken()
    }
}