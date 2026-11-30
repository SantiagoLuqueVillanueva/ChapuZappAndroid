package com.chapuza.chapuzappandroid.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.chapuza.chapuzappandroid.core.data.local.entity.FavoriteProfessionalEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.ProfessionalWithAppointments
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteProfessionalDao {
    @Query("SELECT * FROM favorite_professionals ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavoriteProfessionalEntity>>

    @Transaction
    @Query("SELECT * FROM favorite_professionals ORDER BY createdAt DESC")
    fun observeAllWithAppointments(): Flow<List<ProfessionalWithAppointments>>

    @Query("SELECT * FROM favorite_professionals WHERE id = :id")
    suspend fun getById(id: Long): FavoriteProfessionalEntity?

    @Query("SELECT COUNT(*) FROM favorite_professionals")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(professional: FavoriteProfessionalEntity): Long

    @Update
    suspend fun update(professional: FavoriteProfessionalEntity)

    @Delete
    suspend fun delete(professional: FavoriteProfessionalEntity)

    @Query("DELETE FROM favorite_professionals WHERE id = :id")
    suspend fun deleteById(id: Long)
}
