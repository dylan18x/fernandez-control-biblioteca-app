package com.dylan.fernandez_biblioteca_app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dylan.fernandez_biblioteca_app.data.remote.dto.LoginRequest
import com.dylan.fernandez_biblioteca_app.data.remote.dto.LogoutRequest
import com.dylan.fernandez_biblioteca_app.data.remote.dto.RegisterRequest
import com.dylan.fernandez_biblioteca_app.domain.model.User
import com.dylan.fernandez_biblioteca_app.domain.repository.AuthRepository
import com.dylan.fernandez_biblioteca_app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val isCheckingSession: Boolean = true
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val isAuthenticated = state.map { it.isAuthenticated }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isCheckingSession = state.map { it.isCheckingSession }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val isStaff = currentUser.map { it?.isStaff ?: false }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        checkAuthentication()
    }

    private fun checkAuthentication() {
        viewModelScope.launch {
            userRepository.getCurrentUser()
                .onSuccess { user ->
                    _currentUser.value = user
                    _state.update { it.copy(isAuthenticated = true, isLoading = false, isCheckingSession = false) }
                }
                .onFailure {
                    _state.update { it.copy(isLoading = false, isCheckingSession = false) }
                }
        }
    }

    fun login(username: String, pass: String) {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository.login(LoginRequest(username, pass))
                .onSuccess { 
                    // Forzamos la obtención del usuario actual que ahora incluye el rol de Prefs
                    userRepository.getCurrentUser()
                        .onSuccess { user ->
                            _currentUser.value = user
                            _state.update { it.copy(isAuthenticated = true, isLoading = false, isCheckingSession = false) }
                        }
                        .onFailure {
                            // Si falla el perfil pero tenemos token, intentamos seguir
                            _state.update { it.copy(isAuthenticated = true, isLoading = false, isCheckingSession = false) }
                        }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = error.message ?: "Credenciales inválidas") }
                }
        }
    }

    fun register(username: String, email: String, pass: String, first: String, last: String) {
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository.register(RegisterRequest(username, email, pass, pass, first, last))
                .onSuccess {
                    // REGISTRO EXITOSO: Navegamos inmediatamente
                    _state.update { it.copy(isAuthenticated = true, isLoading = false) }
                    checkAuthentication()
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false, error = error.message ?: "Error al registrar usuario") }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout(LogoutRequest(""))
            _currentUser.value = null
            _state.update { it.copy(isAuthenticated = false) }
        }
    }
}
