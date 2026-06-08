package com.dylan.fernandez_biblioteca_app.presentation.ui.auth

import com.dylan.fernandez_biblioteca_app.domain.model.User

sealed interface AuthUiState {
    data object Idle        : AuthUiState
    data object Loading     : AuthUiState
    data class  Success(val user: User) : AuthUiState
    data class  Error(val message: String)    : AuthUiState
}
