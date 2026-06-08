package com.dylan.fernandez_biblioteca_app.data.repository

import com.dylan.fernandez_biblioteca_app.data.remote.api.ReaderApi
import com.dylan.fernandez_biblioteca_app.data.remote.dto.toDomain
import com.dylan.fernandez_biblioteca_app.data.remote.dto.toRequest
import com.dylan.fernandez_biblioteca_app.domain.model.Reader
import com.dylan.fernandez_biblioteca_app.domain.model.ReaderPayload
import com.dylan.fernandez_biblioteca_app.domain.repository.ReaderRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReaderRepositoryImpl @Inject constructor(
    private val api: ReaderApi
) : ReaderRepository {

    override suspend fun getReaders(search: String?, page: Int?): Result<Pair<List<Reader>, Int>> = runCatching {
        val response = api.getReaders(search, page)
        if (response.isSuccessful) {
            val body = response.body()!!
            Pair(body.results.map { it.toDomain() }, body.count)
        } else error("Error ${response.code()}")
    }

    override suspend fun getReader(id: Int): Result<Reader> = runCatching {
        val response = api.getReader(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun createReader(payload: ReaderPayload): Result<Reader> = runCatching {
        val response = api.createReader(payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun updateReader(id: Int, payload: ReaderPayload): Result<Reader> = runCatching {
        val response = api.updateReader(id, payload.toRequest())
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun deleteReader(id: Int): Result<Unit> = runCatching {
        val response = api.deleteReader(id)
        if (!response.isSuccessful) error("Error ${response.code()}")
    }
}
