package com.chapuza.chapuzappandroid.features.auth.presentation

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.auth.data.IAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterFormState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val direccion: String = "",
    val nombreError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
)

sealed class RegisterUiStateSealed {
    object Initial : RegisterUiStateSealed()
    object Registering : RegisterUiStateSealed()
    object Registered : RegisterUiStateSealed()
    data class Error(val message: String) : RegisterUiStateSealed()
}

@HiltViewModel
class RegisterViewModel @Inject constructor(private val repository: IAuthRepository) : ViewModel() {

    private val _form = MutableStateFlow(RegisterFormState())
    val form: StateFlow<RegisterFormState> = _form.asStateFlow()

    private val _uiState = MutableStateFlow<RegisterUiStateSealed>(RegisterUiStateSealed.Initial)
    val uiState: StateFlow<RegisterUiStateSealed> = _uiState.asStateFlow()

    fun onNombreChange(value: String) {
        _form.update { it.copy(nombre = value, nombreError = null) }
        clearError()
    }

    fun onEmailChange(value: String) {
        _form.update { it.copy(email = value, emailError = null) }
        clearError()
    }

    fun onPasswordChange(value: String) {
        _form.update { it.copy(password = value, passwordError = null) }
        clearError()
    }

    fun onConfirmChange(value: String) {
        _form.update { it.copy(confirmPassword = value, confirmError = null) }
        clearError()
    }

    fun onDireccionChange(value: String) {
        _form.update { it.copy(direccion = value) }
    }

    private fun clearError() {
        if (_uiState.value is RegisterUiStateSealed.Error) {
            _uiState.value = RegisterUiStateSealed.Initial
        }
    }

    fun register() {
        if (_uiState.value is RegisterUiStateSealed.Registering) return

        val form = _form.value
        val nombre = form.nombre.trim()
        val email = form.email.trim()
        val nombreError = if (nombre.length < 2) "Introduce tu nombre" else null
        val emailError = if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) null else "Introduce un correo válido"
        val passwordError = if (form.password.length < 8) "Mínimo 8 caracteres" else null
        val confirmError = if (form.confirmPassword != form.password) "Las contraseñas no coinciden" else null
        if (listOf(nombreError, emailError, passwordError, confirmError).any { it != null }) {
            _form.update {
                it.copy(
                    nombreError = nombreError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError,
                )
            }
            return
        }

        _uiState.value = RegisterUiStateSealed.Registering
        viewModelScope.launch {
            val fallo = repository.register(nombre, email, form.password).exceptionOrNull()
            if (fallo != null) {
                _uiState.value = RegisterUiStateSealed.Error(authErrorMessage(fallo))
                return@launch
            }
            repository.login(email, form.password)
            repository.user.first()
                .onSuccess { _uiState.value = RegisterUiStateSealed.Registered }
                .onFailure { e -> _uiState.value = RegisterUiStateSealed.Error(authErrorMessage(e)) }
        }
    }
}