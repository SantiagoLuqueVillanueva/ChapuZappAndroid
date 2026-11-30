package com.chapuza.chapuzappandroid.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.chapuza.chapuzappandroid.core.data.local.entity.SavedAppointmentEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.SavedAppointmentWithProfessional
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedAppointmentDao {
    @Query("SELECT * FROM saved_appointments ORDER BY id DESC")
    fun observeAll(): Flow<List<SavedAppointmentEntity>>

    @Transaction
    @Query("SELECT * FROM saved_appointments ORDER BY id DESC")
    fun observeAllWithProfessional(): Flow<List<SavedAppointmentWithProfessional>>

    @Query("SELECT * FROM saved_appointments WHERE professionalId = :professionalId ORDER BY id DESC")
    fun observeByProfessional(professionalId: Long): Flow<List<SavedAppointmentEntity>>

    @Query("SELECT * FROM saved_appointments WHERE id = :id")
    suspend fun getById(id: Long): SavedAppointmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(appointment: SavedAppointmentEntity): Long

    @Update
    suspend fun update(appointment: SavedAppointmentEntity)

    @Delete
    suspend fun delete(appointment: SavedAppointmentEntity)

    @Query("DELETE FROM saved_appointments WHERE id = :id")
    suspend fun deleteById(id: Long)
}
