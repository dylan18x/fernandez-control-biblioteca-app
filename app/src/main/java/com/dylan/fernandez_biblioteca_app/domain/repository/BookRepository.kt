package com.dylan.fernandez_biblioteca_app.domain.repository

import com.dylan.fernandez_biblioteca_app.domain.model.Book
import com.dylan.fernandez_biblioteca_app.domain.model.BookFilters
import com.dylan.fernandez_biblioteca_app.domain.model.BookPayload

interface BookRepository {
    suspend fun getBooks(filters: BookFilters = BookFilters()): Result<Pair<List<Book>, Int>>
    suspend fun getBook(id: Int): Result<Book>
    suspend fun createBook(payload: BookPayload): Result<Book>
    suspend fun updateBook(id: Int, payload: BookPayload): Result<Book>
    suspend fun deleteBook(id: Int): Result<Unit>

    suspend fun getStats(): Result<Map<String, Any>>
}