package com.chapuza.chapuzappandroid.features.profile.di

import com.chapuza.chapuzappandroid.features.profile.data.IProfileRepository
import com.chapuza.chapuzappandroid.features.profile.data.ProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface ProfileModule {
    @Binds
    @Singleton
    fun bindProfileRepository(impl: ProfileRepository): IProfileRepository
}