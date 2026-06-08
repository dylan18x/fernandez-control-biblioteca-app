package com.dylan.fernandez_biblioteca_app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.dylan.fernandez_biblioteca_app.domain.model.Reader
import com.dylan.fernandez_biblioteca_app.domain.model.ReaderPayload

data class ReaderDto(
    val id: Int,
    @SerializedName("user") val userId: Int?, // Nullable para Django
    @SerializedName("full_name") val fullName: String,
    val phone: String,
    val email: String,
    @SerializedName("created_at") val createdAt: String,
    val available: Boolean
)

data class ReaderRequestDto(
    @SerializedName("user") val userId: Int?, // Aseguramos que se envíe como 'user'
    @SerializedName("full_name") val fullName: String,
    val phone: String,
    val email: String,
    val available: Boolean
)

fun ReaderDto.toDomain() = Reader(
    id = id,
    userId = userId,
    fullName = fullName,
    phone = phone,
    email = email,
    createdAt = createdAt,
    available = available
)

fun ReaderPayload.toRequest() = ReaderRequestDto(
    userId = userId,
    fullName = fullName,
    phone = phone,
    email = email,
    available = available
)
