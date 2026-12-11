package com.chapuza.chapuzappandroid.features.professionals.di

import com.chapuza.chapuzappandroid.features.professionals.data.IProfessionalsRepository
import com.chapuza.chapuzappandroid.features.professionals.data.ProfessionalsRepository
import com.chapuza.chapuzappandroid.features.professionals.data.remote.IProfessionalsRemoteDataSource
import com.chapuza.chapuzappandroid.features.professionals.data.remote.ProfessionalsRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface ProfessionalsModule {

    @Binds
    @Singleton
    fun bindProfessionalsRepository(impl: ProfessionalsRepository): IProfessionalsRepository

    @Binds
    @Singleton
    fun bindProfessionalsRemoteDataSource(impl: ProfessionalsRemoteDataSource): IProfessionalsRemoteDataSource
}
