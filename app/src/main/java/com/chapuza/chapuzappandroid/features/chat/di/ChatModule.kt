package com.chapuza.chapuzappandroid.features.chat.di

import com.chapuza.chapuzappandroid.features.chat.data.ChatRepository
import com.chapuza.chapuzappandroid.features.chat.data.IChatRepository
import com.chapuza.chapuzappandroid.features.chat.data.remote.ChatRemoteDataSource
import com.chapuza.chapuzappandroid.features.chat.data.remote.IChatRemoteDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface ChatModule {

    @Binds
    @Singleton
    fun bindChatRepository(impl: ChatRepository): IChatRepository

    @Binds
    @Singleton
    fun bindChatRemoteDataSource(impl: ChatRemoteDataSource): IChatRemoteDataSource
}