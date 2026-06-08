package com.dylan.fernandez_biblioteca_app.domain.repository

import com.dylan.fernandez_biblioteca_app.domain.model.Loan
import com.dylan.fernandez_biblioteca_app.domain.model.LoanDetail
import com.dylan.fernandez_biblioteca_app.domain.model.LoanDetailPayload
import com.dylan.fernandez_biblioteca_app.domain.model.LoanPayload

interface LoanRepository {
    suspend fun getLoans(
        readerId: Int? = null,
        status: String? = null,
        search: String? = null,
        page: Int? = null
    ): Result<Pair<List<Loan>, Int>>

    suspend fun getLoan(id: Int): Result<Loan>
    suspend fun createLoan(payload: LoanPayload): Result<Loan>
    suspend fun updateLoan(id: Int, payload: LoanPayload): Result<Loan>
    suspend fun deleteLoan(id: Int): Result<Unit>

    suspend fun getStats(): Result<Map<String, Any>>

    suspend fun createLoanDetail(payload: LoanDetailPayload): Result<LoanDetail>
}
