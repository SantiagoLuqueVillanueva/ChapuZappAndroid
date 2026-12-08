package com.chapuza.chapuzappandroid.features.auth.presentation

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chapuza.chapuzappandroid.features.auth.data.IAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginFormState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
)

sealed class LoginUiStateSealed {
    object Initial : LoginUiStateSealed()
    object LogginIn : LoginUiStateSealed()
    object LoogedIn : LoginUiStateSealed()
    data class Error(val message: String) : LoginUiStateSealed()
}

@HiltViewModel
class LoginViewModel @Inject constructor(private val repository: IAuthRepository) : ViewModel() {
    private val _form = MutableStateFlow(LoginFormState())
    val form: StateFlow<LoginFormState> = _form.asStateFlow()

    private val _uiState = MutableStateFlow<LoginUiStateSealed>(LoginUiStateSealed.Initial)
    val uiState: StateFlow<LoginUiStateSealed> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.user.collect { result ->
                result
                    .onSuccess { _uiState.value = LoginUiStateSealed.LoogedIn }
                    .onFailure { e ->
                        if (_uiState.value is LoginUiStateSealed.LogginIn) {
                            _uiState.value = LoginUiStateSealed.Error(authErrorMessage(e))
                        }
                    }
            }
        }
    }

    fun onEmailChange(value: String) {
        _form.update { it.copy(email = value, emailError = null) }
        clearError()
    }

    fun onPasswordChange(value: String) {
        _form.update { it.copy(password = value, passwordError = null) }
        clearError()
    }

    private fun clearError() {
        if (_uiState.value is LoginUiStateSealed.Error) {
            _uiState.value = LoginUiStateSealed.Initial
        }
    }

    fun login() {
        if (_uiState.value is LoginUiStateSealed.LogginIn) return

        val form = _form.value
        val email = form.email.trim()
        val emailError = if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) null else "Introduce un correo válido"
        val passwordError = if (form.password.isBlank()) "Introduce tu contraseña" else null

        if (emailError != null || passwordError != null) {
            _form.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        _uiState.value = LoginUiStateSealed.LogginIn
        viewModelScope.launch {
            repository.login(email, form.password)
        }
    }

}