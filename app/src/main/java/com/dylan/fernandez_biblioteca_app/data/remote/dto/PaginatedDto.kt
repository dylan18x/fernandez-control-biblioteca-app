package com.dylan.fernandez_biblioteca_app.data.remote.dto

data class PaginatedDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)