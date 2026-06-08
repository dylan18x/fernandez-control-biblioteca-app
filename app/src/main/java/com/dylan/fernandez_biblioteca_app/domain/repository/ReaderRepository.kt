package com.dylan.fernandez_biblioteca_app.domain.repository

import com.dylan.fernandez_biblioteca_app.domain.model.Reader
import com.dylan.fernandez_biblioteca_app.domain.model.ReaderPayload

interface ReaderRepository {
    suspend fun getReaders(search: String? = null, page: Int? = null): Result<Pair<List<Reader>, Int>>
    suspend fun getReader(id: Int): Result<Reader>
    suspend fun createReader(payload: ReaderPayload): Result<Reader>
    suspend fun updateReader(id: Int, payload: ReaderPayload): Result<Reader>
    suspend fun deleteReader(id: Int): Result<Unit>
}
