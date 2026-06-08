package com.dylan.fernandez_biblioteca_app.domain.model

data class LoanDetail(
    val id: Int,
    val loanId: Int,
    val bookId: Int,
    val deliveryDate: String?,
    val observation: String,
)

data class LoanDetailPayload(
    val loanId: Int,
    val bookId: Int,
    val deliveryDate: String?,
    val observation: String,
)