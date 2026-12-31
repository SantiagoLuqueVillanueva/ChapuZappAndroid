package com.chapuza.chapuzappandroid.features.reviews.di

import com.chapuza.chapuzappandroid.features.reviews.data.IResenasRepository
import com.chapuza.chapuzappandroid.features.reviews.data.ResenasRepository
import com.chapuza.chapuzappandroid.features.reviews.data.remote.IResenasRemoteDataSource
import com.chapuza.chapuzappandroid.features.reviews.data.remote.ResenasRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface ReviewsModule {
    @Binds
    @Singleton
    fun bindResenasRepository(impl: ResenasRepository): IResenasRepository

    @Binds
    @Singleton
    fun bindResenasRemoteDataSource(impl: ResenasRemoteDataSource): IResenasRemoteDataSource
}
