package com.chapuza.chapuzappandroid.core.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chapuza.chapuzappandroid.core.data.local.AppDatabase
import com.chapuza.chapuzappandroid.core.data.local.dao.FavoriteProfessionalDao
import com.chapuza.chapuzappandroid.core.data.local.dao.SavedAppointmentDao
import com.chapuza.chapuzappandroid.core.data.local.entity.FavoriteProfessionalEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.SavedAppointmentEntity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        dbProvider: Provider<AppDatabase>,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "chapuzapp_local.db",
        )
            .addCallback(
                object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                            seedInitialData(dbProvider.get())
                        }
                    }
                },
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideFavoriteProfessionalDao(db: AppDatabase): FavoriteProfessionalDao {
        return db.favoriteProfessionalDao()
    }

    @Provides
    @Singleton
    fun provideSavedAppointmentDao(db: AppDatabase): SavedAppointmentDao {
        return db.savedAppointmentDao()
    }

    private suspend fun seedInitialData(db: AppDatabase) {
        val profDao = db.favoriteProfessionalDao()
        val apptDao = db.savedAppointmentDao()

        val javierId = profDao.insert(
            FavoriteProfessionalEntity(
                name = "Javier Moreno",
                sector = "Fontanería",
                rating = 4.9,
                location = "Campanillas, Málaga",
                phone = "952123456",
                notes = "Fontanero de confianza, rápido y limpio.",
            ),
        )
        val martaId = profDao.insert(
            FavoriteProfessionalEntity(
                name = "Marta López",
                sector = "Electricidad",
                rating = 4.8,
                location = "Teatinos, Málaga",
                phone = "611000002",
                notes = "Instaladora autorizada.",
            ),
        )
        val pedroId = profDao.insert(
            FavoriteProfessionalEntity(
                name = "Pedro Luque",
                sector = "Carpintería",
                rating = 4.7,
                location = "Huelin, Málaga",
                phone = "611000004",
                notes = "Montaje de muebles y puertas.",
            ),
        )

        apptDao.insert(
            SavedAppointmentEntity(
                professionalId = javierId,
                service = "Cambio de grifo",
                date = "Jue, 15 oct · 17:00",
                price = 45,
                status = "Confirmed",
                isUpcoming = true,
                notes = "Grifo nuevo de cocina",
            ),
        )
        apptDao.insert(
            SavedAppointmentEntity(
                professionalId = pedroId,
                service = "Montaje de armario",
                date = "Sáb, 17 oct · 11:30",
                price = 60,
                status = "Pending",
                isUpcoming = true,
                notes = "Armario de 3 puertas",
            ),
        )
        apptDao.insert(
            SavedAppointmentEntity(
                professionalId = martaId,
                service = "Revisión de enchufe",
                date = "Vie, 2 oct · 10:00",
                price = 40,
                status = "Completed",
                isUpcoming = false,
                notes = "Todo funcionando",
            ),
        )
    }
}
