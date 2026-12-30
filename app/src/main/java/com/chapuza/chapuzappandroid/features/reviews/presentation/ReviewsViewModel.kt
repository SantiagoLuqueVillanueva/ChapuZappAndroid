package com.chapuza.chapuzappandroid.features.reviews.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.reviews.data.IResenasRepository
import com.chapuza.chapuzappandroid.features.reviews.data.dto.ResenasResponseDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ReviewsUiState {
    object Loading : ReviewsUiState()
    object Empty : ReviewsUiState()
    data class Success(val reviews: ResenasResponseDto) : ReviewsUiState()
    data class Error(val page: Int) : ReviewsUiState()
}

@HiltViewModel
class ReviewsViewModel @Inject constructor(
    private val repository: IResenasRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ReviewsUiState>(ReviewsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun load(professionalId: Int, page: Int) {
        _uiState.value = ReviewsUiState.Loading
        viewModelScope.launch {
            repository.getResenas(professionalId, page)
                .onSuccess {
                    _uiState.value = if (it.data.isEmpty()) ReviewsUiState.Empty
                    else ReviewsUiState.Success(it)
                }
                .onFailure { _uiState.value = ReviewsUiState.Error(page) }
        }
    }
}
