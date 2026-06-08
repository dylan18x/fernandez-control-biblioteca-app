package com.dylan.fernandez_biblioteca_app.domain.repository

import com.dylan.fernandez_biblioteca_app.data.remote.dto.*

interface AuthRepository {
    suspend fun login(request: LoginRequest): Result<AuthResponseDto>
    suspend fun register(request: RegisterRequest): Result<AuthResponseDto>
    suspend fun refreshToken(request: TokenRefreshRequest): Result<TokenRefreshResponseDto>
    suspend fun logout(request: LogoutRequest): Result<Unit>
}
