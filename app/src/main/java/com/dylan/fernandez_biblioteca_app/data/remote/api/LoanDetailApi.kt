package com.dylan.fernandez_biblioteca_app.data.remote.api

import com.dylan.fernandez_biblioteca_app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface LoanDetailApi {
    @GET("loan-details/")
    suspend fun getDetailsByLoan(@Query("loan_id") loanId: Int): Response<List<LoanDetailDto>>

    @POST("loan-details/")
    suspend fun createDetail(@Body request: LoanDetailRequestDto): Response<LoanDetailDto>
}