package com.chapuza.chapuzappandroid.features.chat.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.chapuza.chapuzappandroid.core.navigation.Routes
import com.chapuza.chapuzappandroid.features.chat.data.IChatRepository
import com.chapuza.chapuzappandroid.features.chat.data.dto.MensajeDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ChatUiState {
    object Loading : ChatUiState()
    data class Success(val mensajes: List<MensajeDto>) : ChatUiState()
    data class Error(val message: String) : ChatUiState()
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: IChatRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Routes.ChatRoute>()
    val nombre: String = route.nombre

    private val _uiState = MutableStateFlow<ChatUiState>(ChatUiState.Loading)
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private val _texto = MutableStateFlow("")
    val texto: StateFlow<String> = _texto.asStateFlow()

    private val _enviando = MutableStateFlow(false)
    val enviando: StateFlow<Boolean> = _enviando.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ChatUiState.Loading
            repository.getMensajes(route.idConversacion)
                .onSuccess {
                    _uiState.value = ChatUiState.Success(it)
                    repository.marcarLeidos(route.idConversacion)
                }
                .onFailure { _uiState.value = ChatUiState.Error(chatErrorMessage(it)) }
        }
    }

    fun onTextoChange(value: String) {
        _texto.value = value
    }

    fun esMio(mensaje: MensajeDto): Boolean = mensaje.emisorId != route.interlocutorId

    fun enviar() {
        val limpio = _texto.value.trim()
        if (limpio.isEmpty() || _enviando.value) return

        viewModelScope.launch {
            _enviando.value = true
            repository.enviarMensaje(route.idConversacion, limpio)
                .onSuccess { nuevo ->
                    val actuales = (_uiState.value as? ChatUiState.Success)?.mensajes.orEmpty()
                    _uiState.value = ChatUiState.Success(listOf(nuevo) + actuales)
                    _texto.value = ""
                }
                .onFailure { _message.value = chatErrorMessage(it) }
            _enviando.value = false
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}