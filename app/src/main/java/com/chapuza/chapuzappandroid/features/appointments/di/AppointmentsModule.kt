package com.chapuza.chapuzappandroid.features.appointments.di

import com.chapuza.chapuzappandroid.features.appointments.data.CitasRepository
import com.chapuza.chapuzappandroid.features.appointments.data.ICitasRepository
import com.chapuza.chapuzappandroid.features.appointments.data.remote.CitasRemoteDataSource
import com.chapuza.chapuzappandroid.features.appointments.data.remote.ICitasRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface AppointmentsModule {

    @Binds
    @Singleton
    fun bindCitasRepository(impl: CitasRepository): ICitasRepository

    @Binds
    @Singleton
    fun bindCitasRemoteDataSource(impl: CitasRemoteDataSource): ICitasRemoteDataSource
}
