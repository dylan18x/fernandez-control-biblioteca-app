package com.dylan.fernandez_biblioteca_app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.dylan.fernandez_biblioteca_app.domain.model.Book
import com.dylan.fernandez_biblioteca_app.domain.model.BookPayload

data class BookDto(
    val id: Int,
    @SerializedName("category") val categoryId: Int,
    val title: String,
    val author: String,
    @SerializedName("editorial") val publisher: String,
    @SerializedName("year_publication") val publicationYear: String,
    @SerializedName("available") val isAvailable: Boolean
)

data class BookRequestDto(
    @SerializedName("category") val categoryId: Int,
    val title: String,
    val author: String,
    @SerializedName("editorial") val publisher: String,
    @SerializedName("year_publication") val publicationYear: String,
    @SerializedName("available") val isAvailable: Boolean
)

// Las funciones que necesita BookRepositoryImpl para convertir los datos
fun BookDto.toDomain() = Book(
    id = id,
    categoryId = categoryId,
    title = title,
    author = author,
    publisher = publisher,
    publicationYear = publicationYear,
    isAvailable = isAvailable
)

fun BookPayload.toRequest() = BookRequestDto(
    categoryId = categoryId,
    title = title,
    author = author,
    publisher = publisher,
    publicationYear = publicationYear,
    isAvailable = isAvailable
)