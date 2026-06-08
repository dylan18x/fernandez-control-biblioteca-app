package com.dylan.fernandez_biblioteca_app.domain.model

data class User(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val isStaff: Boolean,
    val isActive: Boolean,
    val dateJoined: String,
)