package com.dylan.fernandez_biblioteca_app.domain.model

data class Book(
    val id: Int,
    val categoryId: Int,
    val title: String,
    val author: String,
    val publisher: String,
    val publicationYear: String,
    val isAvailable: Boolean,
)

data class BookPayload(
    val categoryId: Int,
    val title: String,
    val author: String,
    val publisher: String,
    val publicationYear: String,
    val isAvailable: Boolean = true,
)

data class BookFilters(
    val search: String? = null,
    val categoryId: Int? = null,
    val isAvailable: Boolean? = null,
    val page: Int? = null
)
