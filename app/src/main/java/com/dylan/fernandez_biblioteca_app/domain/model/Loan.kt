package com.dylan.fernandez_biblioteca_app.domain.model

data class Loan(
    val id: Int,
    val readerId: Int,
    val loanDate: String,
    val returnDate: String?,
    val status: String,
    val details: List<LoanDetail> = emptyList()
)

data class LoanPayload(
    val readerId: Int,
    val returnDate: String?,
    val status: String,
)