package com.dylan.fernandez_biblioteca_app.data.repository

import com.dylan.fernandez_biblioteca_app.data.remote.api.LoanApi
import com.dylan.fernandez_biblioteca_app.data.remote.api.LoanDetailApi
import com.dylan.fernandez_biblioteca_app.data.remote.dto.toDomain
import com.dylan.fernandez_biblioteca_app.data.remote.dto.toRequest
import com.dylan.fernandez_biblioteca_app.domain.model.Loan
import com.dylan.fernandez_biblioteca_app.domain.model.LoanDetail
import com.dylan.fernandez_biblioteca_app.domain.model.LoanDetailPayload
import com.dylan.fernandez_biblioteca_app.domain.model.LoanPayload
import com.dylan.fernandez_biblioteca_app.domain.repository.LoanRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LoanRepositoryImpl @Inject constructor(
    private val api: LoanApi,
    private val detailApi: LoanDetailApi
) : LoanRepository {

    override suspend fun getLoans(
        readerId: Int?,
        status: String?,
        search: String?,
        page: Int?
    ): Result<Pair<List<Loan>, Int>> = runCatching {
        val response = api.getLoans(readerId, status, search, page)
        if (response.isSuccessful) {
            val body = response.body()!!
            Pair(body.results.map { it.toDomain() }, body.count)
        } else error("Error ${response.code()}")
    }

    override suspend fun getLoan(id: Int): Result<Loan> = runCatching {
        val response = api.getLoan(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createLoan(payload: LoanPayload): Result<Loan> = runCatching {
        val response = api.createLoan(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun updateLoan(id: Int, payload: LoanPayload): Result<Loan> = runCatching {
        val response = api.updateLoan(id, payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun deleteLoan(id: Int): Result<Unit> = runCatching {
        val response = api.deleteLoan(id)
        if (!response.isSuccessful) error("Error ${response.code()}")
    }

    // AGREGA ESTA IMPLEMENTACIÓN AQUÍ:
    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getLoanStats() // Llama al endpoint de estadísticas en tu LoanApi
        if (response.isSuccessful) {
            response.body() ?: emptyMap()
        } else {
            error("Error ${response.code()}")
        }
    }

    override suspend fun createLoanDetail(payload: LoanDetailPayload): Result<LoanDetail> = runCatching {
        val response = detailApi.createDetail(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }
}