package com.dylan.fernandez_biblioteca_app.data.remote.api

import com.dylan.fernandez_biblioteca_app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface AuthApi {
    @POST("auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponseDto>

    @POST("auth/register/")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponseDto>

    @POST("auth/refresh/")
    suspend fun refreshToken(@Body request: TokenRefreshRequest): Response<TokenRefreshResponseDto>

    @POST("auth/logout/")
    suspend fun logout(@Body request: LogoutRequest): Response<Unit>
}