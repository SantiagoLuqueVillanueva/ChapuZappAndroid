package com.chapuza.chapuzappandroid.core.data.remote

import com.chapuza.chapuzappandroid.features.auth.data.dto.UsuarioDto
import retrofit2.http.GET

interface UsersApi {
    @GET("api/users/me")
    suspend fun getMe(): UsuarioDto
}