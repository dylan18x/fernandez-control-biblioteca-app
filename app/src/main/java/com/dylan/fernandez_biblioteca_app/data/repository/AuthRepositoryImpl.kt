package com.dylan.fernandez_biblioteca_app.data.repository

import android.content.SharedPreferences
import com.dylan.fernandez_biblioteca_app.data.remote.api.AuthApi
import com.dylan.fernandez_biblioteca_app.data.remote.dto.*
import com.dylan.fernandez_biblioteca_app.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val prefs: SharedPreferences
) : AuthRepository {

    override suspend fun login(request: LoginRequest): Result<AuthResponseDto> = runCatching {
        val response = api.login(request)
        if (response.isSuccessful) {
            val body = response.body() ?: throw Exception("Error: Respuesta vacía del servidor")
            // 🚨 CAMBIO AQUÍ: Pasamos también si el usuario es staff (si viene null, por defecto false)
            saveTokens(body.access, body.refresh, body.isStaff ?: false)
            body
        } else {
            val errorBody = response.errorBody()?.string()
            throw Exception(errorBody ?: "Error ${response.code()}: ${response.message()}")
        }
    }

    override suspend fun register(request: RegisterRequest): Result<AuthResponseDto> = runCatching {
        val response = api.register(request)
        if (response.isSuccessful) {
            val body = response.body() ?: throw Exception("Error: Respuesta vacía del servidor")
            // Al registrarse normalmente es un lector básico, pasamos false
            saveTokens(body.access, body.refresh, false)
            body
        } else {
            val errorBody = response.errorBody()?.string()
            throw Exception(errorBody ?: "Error ${response.code()}: ${response.message()}")
        }
    }

    // 🚨 CAMBIO AQUÍ: Agregamos el parámetro isStaffUser
    private fun saveTokens(access: String, refresh: String, isStaffUser: Boolean) {
        prefs.edit()
            .putString("access_token", access)
            .putString("refresh_token", refresh)
            // Guardamos "staff" o "reader" para que coincida con lo que tu app espera leer
            .putString("user_role", if (isStaffUser) "staff" else "reader")
            .commit()
    }

    override suspend fun refreshToken(request: TokenRefreshRequest): Result<TokenRefreshResponseDto> = runCatching {
        val response = api.refreshToken(request)
        if (response.isSuccessful) {
            val body = response.body()!!
            prefs.edit().putString("access_token", body.access).apply()
            body
        } else error("Error ${response.code()}")
    }

    override suspend fun logout(request: LogoutRequest): Result<Unit> = runCatching {
        val response = api.logout(request)
        if (response.isSuccessful) {
            prefs.edit().clear().apply()
        } else error("Error ${response.code()}")
    }
}