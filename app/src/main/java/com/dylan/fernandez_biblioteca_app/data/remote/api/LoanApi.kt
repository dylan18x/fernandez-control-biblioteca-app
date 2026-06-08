package com.dylan.fernandez_biblioteca_app.data.remote.api

import com.dylan.fernandez_biblioteca_app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface LoanApi {
    @GET("loans/")
    suspend fun getLoans(
        @Query("reader_id") readerId: Int?,
        @Query("status") status: String?,
        @Query("search") search: String?,
        @Query("page") page: Int?
    ): Response<PaginatedDto<LoanDto>>

    @GET("loan/{id}/")
    suspend fun getLoan(@Path("id") id: Int): Response<LoanDto>

    @POST("loan/")
    suspend fun createLoan(@Body request: LoanRequestDto): Response<LoanDto>

    @PUT("loan/{id}/")
    suspend fun updateLoan(@Path("id") id: Int, @Body request: LoanRequestDto): Response<LoanDto>

    @DELETE("loan/{id}/")
    suspend fun deleteLoan(@Path("id") id: Int): Response<Unit>
    @GET("loan/stats")
    suspend fun getLoanStats(): Response<Map<String, Any>>
}