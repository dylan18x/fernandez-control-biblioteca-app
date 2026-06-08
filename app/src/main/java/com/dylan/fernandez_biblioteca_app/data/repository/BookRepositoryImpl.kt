package com.dylan.fernandez_biblioteca_app.data.repository

import com.dylan.fernandez_biblioteca_app.data.remote.api.BookApi
import com.dylan.fernandez_biblioteca_app.data.remote.dto.toDomain
import com.dylan.fernandez_biblioteca_app.data.remote.dto.toRequest
import com.dylan.fernandez_biblioteca_app.domain.model.Book
import com.dylan.fernandez_biblioteca_app.domain.model.BookFilters
import com.dylan.fernandez_biblioteca_app.domain.model.BookPayload
import com.dylan.fernandez_biblioteca_app.domain.repository.BookRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepositoryImpl @Inject constructor(
    private val api: BookApi
) : BookRepository {

    override suspend fun getBooks(filters: BookFilters): Result<Pair<List<Book>, Int>> = runCatching {
        val response = api.getBooks(filters.search, filters.categoryId, filters.isAvailable, filters.page)
        if (response.isSuccessful) {
            val body = response.body()!!
            Pair(body.results.map { it.toDomain() }, body.count)
        } else error("Error ${response.code()}")
    }

    override suspend fun getBook(id: Int): Result<Book> = runCatching {
        val response = api.getBook(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createBook(payload: BookPayload): Result<Book> = runCatching {
        val response = api.createBook(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun updateBook(id: Int, payload: BookPayload): Result<Book> = runCatching {
        val response = api.updateBook(id, payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun deleteBook(id: Int): Result<Unit> = runCatching {
        val response = api.deleteBook(id)
        if (!response.isSuccessful) error("Error ${response.code()}")
    }

    // AGREGA ESTA IMPLEMENTACIÓN AQUÍ:
    override suspend fun getStats(): Result<Map<String, Any>> = runCatching {
        val response = api.getBookStats() // Llama al endpoint de estadísticas en tu API
        if (response.isSuccessful) {
            response.body() ?: emptyMap()
        } else {
            error("Error ${response.code()}")
        }
    }
}