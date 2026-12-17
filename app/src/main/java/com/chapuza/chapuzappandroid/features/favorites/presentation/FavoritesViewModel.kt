package com.chapuza.chapuzappandroid.features.favorites.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.core.data.local.entity.FavoriteProfessionalEntity
import com.chapuza.chapuzappandroid.core.data.local.entity.ProfessionalWithAppointments
import com.chapuza.chapuzappandroid.core.data.repository.LocalDataRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: LocalDataRepository,
) : ViewModel() {
    val favorites: StateFlow<List<ProfessionalWithAppointments>> =
        repository.observeFavoritesWithAppointments()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )

    fun addFavorite(
        name: String,
        sector: String,
        rating: Double,
        location: String,
        phone: String,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.addFavorite(
                FavoriteProfessionalEntity(
                    name = name.trim(),
                    sector = sector.trim(),
                    rating = rating,
                    location = location.trim(),
                    phone = phone.trim(),
                    notes = notes.trim(),
                ),
            )
        }
    }

    fun updateFavorite(
        existing: FavoriteProfessionalEntity,
        name: String,
        sector: String,
        rating: Double,
        location: String,
        phone: String,
        notes: String,
    ) {
        viewModelScope.launch {
            repository.updateFavorite(
                existing.copy(
                    name = name.trim(),
                    sector = sector.trim(),
                    rating = rating,
                    location = location.trim(),
                    phone = phone.trim(),
                    notes = notes.trim(),
                ),
            )
        }
    }

    fun deleteFavorite(professional: FavoriteProfessionalEntity) {
        viewModelScope.launch {
            repository.deleteFavorite(professional)
        }
    }
}
