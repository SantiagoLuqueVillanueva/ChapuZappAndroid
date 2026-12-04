package com.chapuza.chapuzappandroid.features.auth.di

import com.chapuza.chapuzappandroid.features.auth.data.AuthRepository
import com.chapuza.chapuzappandroid.features.auth.data.IAuthRepository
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
    fun bindsAuthRepository(r: AuthRepository): IAuthRepository

    @Binds
    @Singleton
    fun bindAuthRemoteDataSource(ds: AuthRemoteDataSource): IAuthRemoteDataSource
}