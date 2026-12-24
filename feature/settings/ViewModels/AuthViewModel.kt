package com.finpulse.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.finpulse.core.data.repository.AuthRepository
import com.finpulse.core.data.repository.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isRegisterMode: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isLoggedIn: Boolean = false,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value.take(120), error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value.take(64), error = null) }
    }

    fun toggleMode() {
        _uiState.update { it.copy(isRegisterMode = !it.isRegisterMode, error = null) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        val email = state.email.trim()
        if (!email.contains('@') || email.length < 5) {
            _uiState.update { it.copy(error = "Введите корректный email") }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(error = "Пароль должен быть не короче 6 символов") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = if (state.isRegisterMode) {
                authRepository.register(email, state.password)
            } else {
                authRepository.login(email, state.password)
            }
            when (result) {
                AuthResult.Success -> _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
                is AuthResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }
}
