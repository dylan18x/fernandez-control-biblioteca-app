package com.dylan.fernandez_biblioteca_app.domain.model

data class CategoryBook(
    val id: Int,
    val name: String,
    val description: String,
    val isActive: Boolean,
)

data class CategoryBookPayload(
    val name: String,
    val description: String,
    val isActive: Boolean = true,
)