package com.chapuza.chapuzappandroid.features.auth.di

import com.chapuza.chapuzappandroid.features.auth.data.AuthRepository
import com.chapuza.chapuzappandroid.features.auth.data.IAuthRepository
import com.chapuza.chapuzappandroid.features.auth.data.local.AuthLocalDataSource
import com.chapuza.chapuzappandroid.features.auth.data.local.IAuthLocalDataSource
import com.chapuza.chapuzappandroid.features.auth.data.remote.AuthRemoteDataSource
import com.chapuza.chapuzappandroid.features.auth.data.remote.IAuthRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface AuthModule {

    @Binds
    @Singleton
    fun bindAuthRepository(impl: AuthRepository): IAuthRepository

    @Binds
    @Singleton
    fun bindAuthLocalDataSource(impl: AuthLocalDataSource): IAuthLocalDataSource

    @Binds
    @Singleton
    fun bindAuthRemoteDataSource(impl: AuthRemoteDataSource): IAuthRemoteDataSource
}
