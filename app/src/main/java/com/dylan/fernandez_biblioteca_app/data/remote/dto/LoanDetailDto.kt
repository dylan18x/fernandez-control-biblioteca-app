package com.dylan.fernandez_biblioteca_app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.dylan.fernandez_biblioteca_app.domain.model.LoanDetail
import com.dylan.fernandez_biblioteca_app.domain.model.LoanDetailPayload

data class LoanDetailDto(
    val id: Int,
    @SerializedName("loan") val loanId: Int,
    @SerializedName("book") val bookId: Int,
    @SerializedName("delivery_date") val deliveryDate: String?,
    val observation: String
)

data class LoanDetailRequestDto(
    @SerializedName("loan") val loanId: Int,
    @SerializedName("book") val bookId: Int,
    @SerializedName("delivery_date") val deliveryDate: String?,
    val observation: String
)

fun LoanDetailDto.toDomain() = LoanDetail(
    id = id,
    loanId = loanId,
    bookId = bookId,
    deliveryDate = deliveryDate,
    observation = observation
)

fun LoanDetailPayload.toRequest() = LoanDetailRequestDto(
    loanId = loanId,
    bookId = bookId,
    deliveryDate = deliveryDate,
    observation = observation
)