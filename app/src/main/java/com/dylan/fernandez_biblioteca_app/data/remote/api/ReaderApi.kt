package com.dylan.fernandez_biblioteca_app.data.remote.api

import com.dylan.fernandez_biblioteca_app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ReaderApi {
    @GET("reader/")
    suspend fun getReaders(
        @Query("search") search: String?,
        @Query("page") page: Int?
    ): Response<PaginatedDto<ReaderDto>>

    @GET("reader/{id}/")
    suspend fun getReader(@Path("id") id: Int): Response<ReaderDto>

    @POST("reader/")
    suspend fun createReader(@Body request: ReaderRequestDto): Response<ReaderDto>

    @PUT("reader/{id}/")
    suspend fun updateReader(@Path("id") id: Int, @Body request: ReaderRequestDto): Response<ReaderDto>

    @DELETE("reader/{id}/")
    suspend fun deleteReader(@Path("id") id: Int): Response<Unit>
}