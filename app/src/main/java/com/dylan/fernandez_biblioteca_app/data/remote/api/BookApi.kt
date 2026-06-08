package com.dylan.fernandez_biblioteca_app.data.remote.api

import com.dylan.fernandez_biblioteca_app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface BookApi {
    @GET("books/")
    suspend fun getBooks(
        @Query("search") search: String?,
        @Query("category") categoryId: Int?,
        @Query("is_available") isAvailable: Boolean?,
        @Query("page") page: Int?
    ): Response<PaginatedDto<BookDto>>

    @GET("books/{id}/")
    suspend fun getBook(@Path("id") id: Int): Response<BookDto>

    @POST("books/")
    suspend fun createBook(@Body request: BookRequestDto): Response<BookDto>

    @PUT("books/{id}/")
    suspend fun updateBook(@Path("id") id: Int, @Body request: BookRequestDto): Response<BookDto>

    @DELETE("books/{id}/")
    suspend fun deleteBook(@Path("id") id: Int): Response<Unit>
    @GET("books/stats")
    suspend fun getBookStats(): Response<Map<String, Any>>
}