package com.dylan.fernandez_biblioteca_app.domain.model

data class Reader(
    val id: Int,
    val userId: Int?, // Cambiado a Int? para soportar nulos de Django
    val fullName: String,
    val phone: String,
    val email: String,
    val createdAt: String,
    val available: Boolean,
)

data class ReaderPayload(
    val userId: Int?, // Cambiado a Int? para evitar el reseteo a 0
    val fullName: String,
    val phone: String,
    val email: String,
    val available: Boolean = true,
)
