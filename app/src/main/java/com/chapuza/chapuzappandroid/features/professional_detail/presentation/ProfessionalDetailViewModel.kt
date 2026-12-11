package com.chapuza.chapuzappandroid.features.professional_detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.professionals.data.IProfessionalsRepository
import com.chapuza.chapuzappandroid.features.professionals.data.dto.ProfesionalDetalleDto
import com.chapuza.chapuzappandroid.features.professionals.presentation.professionalErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ProfessionalDetailUiStateSealed {
    object Loading : ProfessionalDetailUiStateSealed()
    object Empty : ProfessionalDetailUiStateSealed()
    data class Success(val professional: ProfesionalDetalleDto) : ProfessionalDetailUiStateSealed()
    data class Error(val message: String) : ProfessionalDetailUiStateSealed()
}

@HiltViewModel
class ProfessionalDetailViewModel @Inject constructor(
    private val repository: IProfessionalsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfessionalDetailUiStateSealed>(ProfessionalDetailUiStateSealed.Loading)
    val uiState: StateFlow<ProfessionalDetailUiStateSealed> = _uiState.asStateFlow()

    private var lastLoadedId: String? = null

    fun loadProfessional(professionalId: String) {
        if (lastLoadedId == professionalId && _uiState.value is ProfessionalDetailUiStateSealed.Success) {
            return
        }
        lastLoadedId = professionalId
        val id = professionalId.toIntOrNull()
        if (id == null) {
            _uiState.value = ProfessionalDetailUiStateSealed.Empty
            return
        }

        _uiState.value = ProfessionalDetailUiStateSealed.Loading
        viewModelScope.launch {
            repository.getProfessionalById(id)
                .onSuccess { professional ->
                    _uiState.value = ProfessionalDetailUiStateSealed.Success(professional)
                }
                .onFailure { e ->
                    _uiState.value = ProfessionalDetailUiStateSealed.Error(professionalErrorMessage(e))
                }
        }
    }

    fun retry() {
        val id = lastLoadedId ?: return
        lastLoadedId = null
        loadProfessional(id)
    }
}
