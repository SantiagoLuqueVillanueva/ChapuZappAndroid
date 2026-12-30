package com.chapuza.chapuzappandroid.features.messages.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.chat.data.IChatRepository
import com.chapuza.chapuzappandroid.features.chat.data.dto.ConversacionDto
import com.chapuza.chapuzappandroid.features.chat.presentation.chatErrorMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class MessagesUiState {
    object Loading : MessagesUiState()
    data class Success(val conversaciones: List<ConversacionDto>) : MessagesUiState()
    data class Error(val message: String) : MessagesUiState()
}

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val repository: IChatRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MessagesUiState>(MessagesUiState.Loading)
    val uiState: StateFlow<MessagesUiState> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    fun load() {
        viewModelScope.launch {
            if (_uiState.value !is MessagesUiState.Success) {
                _uiState.value = MessagesUiState.Loading
            }
            repository.getConversaciones()
                .onSuccess { _uiState.value = MessagesUiState.Success(it) }
                .onFailure { _uiState.value = MessagesUiState.Error(chatErrorMessage(it)) }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }
}