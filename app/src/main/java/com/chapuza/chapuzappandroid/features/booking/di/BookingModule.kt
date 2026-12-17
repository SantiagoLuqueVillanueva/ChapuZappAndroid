package com.chapuza.chapuzappandroid.features.booking.di

import com.chapuza.chapuzappandroid.features.booking.data.BookingRepository
import com.chapuza.chapuzappandroid.features.booking.data.IBookingRepository
import com.chapuza.chapuzappandroid.features.booking.data.remote.BookingRemoteDataSource
import com.chapuza.chapuzappandroid.features.booking.data.remote.IBookingRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface BookingModule {

    @Binds
    @Singleton
    fun bindBookingRepository(impl: BookingRepository): IBookingRepository

    @Binds
    @Singleton
    fun bindBookingRemoteDataSource(impl: BookingRemoteDataSource): IBookingRemoteDataSource
}