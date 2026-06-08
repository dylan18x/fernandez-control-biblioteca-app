package com.dylan.fernandez_biblioteca_app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.dylan.fernandez_biblioteca_app.domain.model.CategoryBook
import com.dylan.fernandez_biblioteca_app.domain.model.CategoryBookPayload

data class CategoryBookDto(
    val id: Int,
    val name: String,
    val description: String,
    @SerializedName("is_active") val isActive: Boolean
)

data class CategoryBookRequestDto(
    val name: String,
    val description: String,
    @SerializedName("is_active") val isActive: Boolean
)

fun CategoryBookDto.toDomain() = CategoryBook(
    id = id,
    name = name,
    description = description,
    isActive = isActive
)

fun CategoryBookPayload.toRequest() = CategoryBookRequestDto(
    name = name,
    description = description,
    isActive = isActive
)