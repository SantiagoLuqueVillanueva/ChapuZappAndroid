package com.chapuza.chapuzappandroid.features.auth.data.local

import kotlinx.coroutines.flow.Flow

interface IAuthLocalDataSource {
    val token: Flow<String?>
    suspend fun saveToken(token: String)
    suspend fun clearToken()
}