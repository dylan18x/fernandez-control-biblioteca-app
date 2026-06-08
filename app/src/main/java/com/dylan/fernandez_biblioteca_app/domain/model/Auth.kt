package com.dylan.fernandez_biblioteca_app.domain.model

data class AuthUser(
    val userId: Int,
    val username: String,
    val email: String,
    val isStaff: Boolean,
    val accessToken: String,
    val refreshToken: String,
)