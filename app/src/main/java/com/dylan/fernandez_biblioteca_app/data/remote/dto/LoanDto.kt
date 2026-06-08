package com.dylan.fernandez_biblioteca_app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.dylan.fernandez_biblioteca_app.domain.model.Loan
import com.dylan.fernandez_biblioteca_app.domain.model.LoanPayload

data class LoanDto(
    val id: Int,
    @SerializedName("reader") val readerId: Int,
    @SerializedName("loan_date") val loanDate: String,
    @SerializedName("return_date") val returnDate: String?,
    val status: String
)

data class LoanRequestDto(
    @SerializedName("reader") val readerId: Int,
    @SerializedName("return_date") val returnDate: String?,
    val status: String
)

fun LoanDto.toDomain() = Loan(
    id = id,
    readerId = readerId,
    loanDate = loanDate,
    returnDate = returnDate,
    status = status
)

fun LoanPayload.toRequest() = LoanRequestDto(
    readerId = readerId,
    returnDate = returnDate,
    status = status
)