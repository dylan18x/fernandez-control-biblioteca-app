package com.dylan.fernandez_biblioteca_app.data.remote.api

import com.dylan.fernandez_biblioteca_app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface CategoryBookApi {
    @GET("category-books/")
    suspend fun getCategories(@Query("search") search: String?): Response<PaginatedDto<CategoryBookDto>>

    @GET("category-books/{id}/")
    suspend fun getCategory(@Path("id") id: Int): Response<CategoryBookDto>

    @POST("category-books/")
    suspend fun createCategory(@Body request: CategoryBookRequestDto): Response<CategoryBookDto>

    @PUT("category-books/{id}/")
    suspend fun updateCategory(@Path("id") id: Int, @Body request: CategoryBookRequestDto): Response<CategoryBookDto>

    @DELETE("category-books/{id}/")
    suspend fun deleteCategory(@Path("id") id: Int): Response<Unit>
}