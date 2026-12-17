package com.chapuza.chapuzappandroid.features.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.professionals.data.IProfessionalsRepository
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.SectorDto
import com.chapuza.chapuzappandroid.features.professionals.presentation.professionalErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class HomeUiStateSealed {
    object Loading : HomeUiStateSealed()
    object Empty : HomeUiStateSealed()
    data class Success(
        val professionals: List<ProfesionalDto>,
        val hasMore: Boolean,
        val isLoadingMore: Boolean = false,
    ) : HomeUiStateSealed()
    data class Error(val message: String) : HomeUiStateSealed()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: IProfessionalsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiStateSealed>(HomeUiStateSealed.Loading)
    val uiState: StateFlow<HomeUiStateSealed> = _uiState.asStateFlow()

    private val _sectors = MutableStateFlow<List<SectorDto>>(emptyList())
    val sectors: StateFlow<List<SectorDto>> = _sectors.asStateFlow()

    private val _selectedSector = MutableStateFlow<String?>(null)
    val selectedSector: StateFlow<String?> = _selectedSector.asStateFlow()

    private var currentPage = 1

    init {
        loadSectors()
        loadProfessionals(reset = true)
    }

    fun selectCategory(sectorName: String?) {
        if (_selectedSector.value == sectorName && _uiState.value !is HomeUiStateSealed.Error) return
        _selectedSector.value = sectorName
        loadProfessionals(reset = true)
    }

    fun retry() {
        if (_sectors.value.isEmpty()) {
            loadSectors()
        }
        loadProfessionals(reset = true)
    }

    fun loadNextPage() {
        val currentState = _uiState.value as? HomeUiStateSealed.Success ?: return
        if (!currentState.hasMore || currentState.isLoadingMore) return

        _uiState.value = currentState.copy(isLoadingMore = true)
        viewModelScope.launch {
            val nextPage = currentPage + 1
            repository.getProfessionals(
                sector = _selectedSector.value,
                page = nextPage,
                limit = PAGE_LIMIT,
            ).onSuccess { response ->
                currentPage = response.pagination.page
                val combined = currentState.professionals + response.data
                _uiState.value = HomeUiStateSealed.Success(
                    professionals = combined,
                    hasMore = response.pagination.page < response.pagination.totalPages,
                    isLoadingMore = false,
                )
            }.onFailure {
                _uiState.value = currentState.copy(isLoadingMore = false)
            }
        }
    }

    private fun loadSectors() {
        viewModelScope.launch {
            repository.getSectors()
                .onSuccess { list -> _sectors.value = list }
        }
    }

    private fun loadProfessionals(reset: Boolean) {
        if (reset) {
            currentPage = 1
            _uiState.value = HomeUiStateSealed.Loading
        }
        viewModelScope.launch {
            repository.getProfessionals(
                sector = _selectedSector.value,
                page = currentPage,
                limit = PAGE_LIMIT,
            ).onSuccess { response ->
                if (response.data.isEmpty()) {
                    _uiState.value = HomeUiStateSealed.Empty
                } else {
                    _uiState.value = HomeUiStateSealed.Success(
                        professionals = response.data,
                        hasMore = response.pagination.page < response.pagination.totalPages,
                    )
                }
            }.onFailure { e ->
                _uiState.value = HomeUiStateSealed.Error(professionalErrorMessage(e))
            }
        }
    }

    private companion object {
        const val PAGE_LIMIT = 10
    }
}
