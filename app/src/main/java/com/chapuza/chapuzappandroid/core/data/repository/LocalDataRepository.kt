package com.chapuza.chapuzappandroid.core.data.repository

import com.chapuza.chapuzappandroid.core.data.local.dao.FavoriteProfessionalDao
import com.chapuza.chapuzappandroid.core.data.local.dao.SavedAppointmentDao
import com.chapuza.chapuzappandroid.core.data.local.entity.FavoriteProfessionalEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.ProfessionalWithAppointments
import com.chapuza.chapuzappandroid.core.data.local.entity.SavedAppointmentEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.SavedAppointmentWithProfessional
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataRepository @Inject constructor(
    private val favoriteProfessionalDao: FavoriteProfessionalDao,
    private val savedAppointmentDao: SavedAppointmentDao,
) {
    // --- CRUD Profesionales Favoritos ---

    fun observeFavorites(): Flow<List<FavoriteProfessionalEntity>> {
        return favoriteProfessionalDao.observeAll()
    }

    fun observeFavoritesWithAppointments(): Flow<List<ProfessionalWithAppointments>> {
        return favoriteProfessionalDao.observeAllWithAppointments()
    }

    suspend fun getFavoriteById(id: Long): FavoriteProfessionalEntity? {
        return favoriteProfessionalDao.getById(id)
    }

    suspend fun addFavorite(professional: FavoriteProfessionalEntity): Long {
        return favoriteProfessionalDao.insert(professional)
    }

    suspend fun updateFavorite(professional: FavoriteProfessionalEntity) {
        favoriteProfessionalDao.update(professional)
    }

    suspend fun deleteFavorite(professional: FavoriteProfessionalEntity) {
        favoriteProfessionalDao.delete(professional)
    }

    suspend fun deleteFavoriteById(id: Long) {
        favoriteProfessionalDao.deleteById(id)
    }

    // --- CRUD Citas Guardadas ---

    fun observeAppointments(): Flow<List<SavedAppointmentEntity>> {
        return savedAppointmentDao.observeAll()
    }

    fun observeAppointmentsWithProfessional(): Flow<List<SavedAppointmentWithProfessional>> {
        return savedAppointmentDao.observeAllWithProfessional()
    }

    fun observeAppointmentsByProfessional(professionalId: Long): Flow<List<SavedAppointmentEntity>> {
        return savedAppointmentDao.observeByProfessional(professionalId)
    }

    suspend fun getAppointmentById(id: Long): SavedAppointmentEntity? {
        return savedAppointmentDao.getById(id)
    }

    suspend fun addAppointment(appointment: SavedAppointmentEntity): Long {
        return savedAppointmentDao.insert(appointment)
    }

    suspend fun updateAppointment(appointment: SavedAppointmentEntity) {
        savedAppointmentDao.update(appointment)
    }

    suspend fun deleteAppointment(appointment: SavedAppointmentEntity) {
        savedAppointmentDao.delete(appointment)
    }

    suspend fun deleteAppointmentById(id: Long) {
        savedAppointmentDao.deleteById(id)
    }
}
