package com.chapuza.chapuzappandroid.core.di

import com.chapuza.chapuzappandroid.BuildConfig
import com.chapuza.chapuzappandroid.core.data.remote.AuthInterceptor
import com.chapuza.chapuzappandroid.core.data.remote.ChapuzappApi
import com.chapuza.chapuzappandroid.core.data.remote.UsersApi
import com.chapuza.chapuzappandroid.features.appointments.data.remote.CitasApi
import com.chapuza.chapuzappandroid.features.auth.data.remote.AuthApi
import com.chapuza.chapuzappandroid.features.booking.data.remote.BookingApi
import com.chapuza.chapuzappandroid.features.professionals.data.remote.ProfessionalsApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton
import java.util.concurrent.TimeUnit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    // TODO Esto no deberia ser asi, lo que se hace

    @Provides
    @Singleton
    fun provideApi(retrofit: Retrofit): ChapuzappApi {
        return retrofit.create(ChapuzappApi::class.java)
    }
    @Provides
    @Singleton
    fun provideProfessionalsApi(retrofit: Retrofit): ProfessionalsApi {
        return retrofit.create(ProfessionalsApi::class.java)
    }
//    @Provides
//    @Singleton
//    fun provideAuthApi(retrofit: Retrofit): AuthApi {
//        return retrofit.create(AuthApi::class.java)
//    }
//
//    @Provides
//    @Singleton
//    fun provideUsersApi(retrofit: Retrofit): UsersApi {
//        return retrofit.create(UsersApi::class.java)
//    }
//
//    @Provides
//    @Singleton
//    fun provideCitasApi(retrofit: Retrofit): CitasApi {
//        return retrofit.create(CitasApi::class.java)
//    }
//
//    @Provides
//    @Singleton
//    fun provideBookingApi(retrofit: Retrofit): BookingApi {
//        return retrofit.create(BookingApi::class.java)
//    }
}