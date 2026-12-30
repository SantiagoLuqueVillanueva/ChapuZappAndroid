package com.chapuza.chapuzappandroid.features.reviews.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.reviews.data.IResenasRepository
import com.chapuza.chapuzappandroid.features.reviews.data.dto.CrearResenaRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

sealed class ReviewFormState {
    object Closed : ReviewFormState()
    object Checking : ReviewFormState()
    object CheckFailed : ReviewFormState()
    object Reviewed : ReviewFormState()
    object Sent : ReviewFormState()
    object Unavailable : ReviewFormState()
    data class Editing(
        val rating: Int = 0,
        val comment: String = "",
        val sending: Boolean = false,
        val failed: Boolean = false,
    ) : ReviewFormState() {
        val canSend get() = rating in 1..5 && comment.length <= 1000 && !sending
    }
}

@HiltViewModel
class ReviewFormViewModel @Inject constructor(
    private val repository: IResenasRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ReviewFormState>(ReviewFormState.Closed)
    val uiState = _uiState.asStateFlow()
    private val _reviewed = MutableStateFlow<Set<Int>>(emptySet())
    val reviewed = _reviewed.asStateFlow()

    private var appointmentId = 0
    private var professionalId = 0
    private var checkJob: kotlinx.coroutines.Job? = null

    fun open(id: Int, professional: Int) {
        if (_uiState.value != ReviewFormState.Closed || id in _reviewed.value) return
        appointmentId = id
        professionalId = professional
        check()
    }

    fun check() {
        _uiState.value = ReviewFormState.Checking
        checkJob = viewModelScope.launch {
            repository.tieneResena(professionalId, appointmentId)
                .onSuccess { exists ->
                    if (exists) markReviewed(ReviewFormState.Reviewed)
                    else _uiState.value = ReviewFormState.Editing()
                }
                .onFailure { _uiState.value = ReviewFormState.CheckFailed }
        }
    }

    fun edit(rating: Int, comment: String) {
        val state = _uiState.value as? ReviewFormState.Editing ?: return
        if (!state.sending && rating in 0..5 && comment.length <= 1000) {
            _uiState.value = ReviewFormState.Editing(rating, comment)
        }
    }

    fun submit() {
        val state = _uiState.value as? ReviewFormState.Editing ?: return
        if (!state.canSend) return
        _uiState.value = state.copy(sending = true, failed = false)
        viewModelScope.launch {
            val request = CrearResenaRequest(state.rating, state.comment.trim().ifEmpty { null })
            repository.crearResena(appointmentId, request)
                .onSuccess { markReviewed(ReviewFormState.Sent) }
                .onFailure { error ->
                    if (error is HttpException && error.code() == 409) {
                        // La cita puede haber cambiado de estado o haberse valorado en la web.
                        repository.tieneResena(professionalId, appointmentId)
                            .onSuccess {
                                if (it) markReviewed(ReviewFormState.Reviewed)
                                else _uiState.value = ReviewFormState.Unavailable
                            }
                            .onFailure { _uiState.value = ReviewFormState.CheckFailed }
                    } else {
                        _uiState.value = state.copy(failed = true)
                    }
                }
        }
    }

    private fun markReviewed(state: ReviewFormState) {
        _reviewed.value += appointmentId
        _uiState.value = state
    }

    fun dismiss() {
        if ((_uiState.value as? ReviewFormState.Editing)?.sending == true) return
        checkJob?.cancel()
        _uiState.value = ReviewFormState.Closed
    }
}
