package com.chapuza.chapuzappandroid.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.chapuza.chapuzappandroid.core.data.local.dao.FavoriteProfessionalDao
import com.chapuza.chapuzappandroid.core.data.local.dao.SavedAppointmentDao
import com.chapuza.chapuzappandroid.core.data.local.entity.FavoriteProfessionalEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.SavedAppointmentEntity

@Database(
    entities = [
        FavoriteProfessionalEntity::class,
        SavedAppointmentEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteProfessionalDao(): FavoriteProfessionalDao
    abstract fun savedAppointmentDao(): SavedAppointmentDao
}
