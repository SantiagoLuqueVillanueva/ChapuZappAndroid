package com.chapuza.chapuzappandroid.features.search.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.professionals.data.IProfessionalsRepository
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDto
import com.chapuza.chapuzappandroid.features.professionals.data.dto.SectorDto
import com.chapuza.chapuzappandroid.features.professionals.presentation.professionalErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchFilterState(
    val query: String = "",
    val selectedSector: String? = null,
    val maxPrice: Int? = null,
    val minRating: Double? = null,
)

sealed class SearchUiStateSealed {
    object Loading : SearchUiStateSealed()
    object Empty : SearchUiStateSealed()
    data class Success(
        val professionals: List<ProfesionalDto>,
        val hasMore: Boolean,
        val isLoadingMore: Boolean = false,
    ) : SearchUiStateSealed()
    data class Error(val message: String) : SearchUiStateSealed()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: IProfessionalsRepository,
) : ViewModel() {

    private val _filters = MutableStateFlow(SearchFilterState())
    val filters: StateFlow<SearchFilterState> = _filters.asStateFlow()

    private val _sectors = MutableStateFlow<List<SectorDto>>(emptyList())
    val sectors: StateFlow<List<SectorDto>> = _sectors.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiStateSealed>(SearchUiStateSealed.Loading)
    val uiState: StateFlow<SearchUiStateSealed> = _uiState.asStateFlow()

    private var currentPage = 1
    private var searchJob: Job? = null

    init {
        loadSectors()
        search(immediate = true)
    }

    fun onQueryChange(value: String) {
        _filters.update { it.copy(query = value) }
        search(immediate = false)
    }

    fun onSectorSelected(sector: String?) {
        val next = if (_filters.value.selectedSector == sector) null else sector
        _filters.update { it.copy(selectedSector = next) }
        search(immediate = true)
    }

    fun onMaxPriceSelected(maxPrice: Int?) {
        val next = if (_filters.value.maxPrice == maxPrice) null else maxPrice
        _filters.update { it.copy(maxPrice = next) }
        search(immediate = true)
    }

    fun onMinRatingSelected(minRating: Double?) {
        val next = if (_filters.value.minRating == minRating) null else minRating
        _filters.update { it.copy(minRating = next) }
        search(immediate = true)
    }

    fun clearFilters() {
        _filters.value = SearchFilterState()
        search(immediate = true)
    }

    fun retry() {
        if (_sectors.value.isEmpty()) {
            loadSectors()
        }
        search(immediate = true)
    }

    fun loadNextPage() {
        val currentState = _uiState.value as? SearchUiStateSealed.Success ?: return
        if (!currentState.hasMore || currentState.isLoadingMore) return

        _uiState.value = currentState.copy(isLoadingMore = true)
        val activeFilters = _filters.value
        viewModelScope.launch {
            val nextPage = currentPage + 1
            repository.getProfessionals(
                query = activeFilters.query,
                sector = activeFilters.selectedSector,
                precioMax = activeFilters.maxPrice,
                valoracionMin = activeFilters.minRating,
                page = nextPage,
                limit = PAGE_LIMIT,
            ).onSuccess { response ->
                currentPage = response.pagination.page
                _uiState.value = SearchUiStateSealed.Success(
                    professionals = currentState.professionals + response.data,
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

    private fun search(immediate: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (!immediate) {
                delay(300L)
            }
            currentPage = 1
            _uiState.value = SearchUiStateSealed.Loading
            val activeFilters = _filters.value
            repository.getProfessionals(
                query = activeFilters.query,
                sector = activeFilters.selectedSector,
                precioMax = activeFilters.maxPrice,
                valoracionMin = activeFilters.minRating,
                page = currentPage,
                limit = PAGE_LIMIT,
            ).onSuccess { response ->
                if (response.data.isEmpty()) {
                    _uiState.value = SearchUiStateSealed.Empty
                } else {
                    _uiState.value = SearchUiStateSealed.Success(
                        professionals = response.data,
                        hasMore = response.pagination.page < response.pagination.totalPages,
                    )
                }
            }.onFailure { e ->
                _uiState.value = SearchUiStateSealed.Error(professionalErrorMessage(e))
            }
        }
    }

    private companion object {
        const val PAGE_LIMIT = 10
    }
}
