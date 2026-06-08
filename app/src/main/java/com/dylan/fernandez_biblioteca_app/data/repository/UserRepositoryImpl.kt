package com.dylan.fernandez_biblioteca_app.data.repository

import android.content.SharedPreferences
import com.dylan.fernandez_biblioteca_app.data.remote.api.UserApi
import com.dylan.fernandez_biblioteca_app.data.remote.dto.toDomain
import com.dylan.fernandez_biblioteca_app.domain.model.User
import com.dylan.fernandez_biblioteca_app.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val api: UserApi,
    private val prefs: SharedPreferences
) : UserRepository {

    override suspend fun getUsers(
        search:   String?,
        isStaff:  Boolean?,
        isActive: Boolean?,
        page:     Int?,
    ): Result<Pair<List<User>, Int>> = runCatching {
        val response = api.getUsers(search, isStaff, isActive, page)
        if (response.isSuccessful) {
            val body = response.body()!!
            Pair(body.results.map { it.toDomain() }, body.count)
        } else error("Error ${response.code()}")
    }

    override suspend fun getUser(id: Int): Result<User> = runCatching {
        val response = api.getUser(id)
        if (response.isSuccessful) response.body()!!.toDomain()
        else error("Error ${response.code()}")
    }

    override suspend fun deleteUser(id: Int): Result<Unit> = runCatching {
        val response = api.deleteUser(id)
        if (!response.isSuccessful) error("Error ${response.code()}")
    }

    override suspend fun toggleActive(id: Int): Result<Boolean> = runCatching {
        val response = api.toggleActive(id)
        if (response.isSuccessful) response.body()?.isActive ?: false
        else error("Error ${response.code()}")
    }

    override suspend fun getStats(): Result<Map<String, Int>> = runCatching {
        val response = api.getStats()
        if (response.isSuccessful) {
            val s = response.body()!!
            mapOf(
                "total"    to s.total,
                "active"   to s.active,
                "inactive" to s.inactive,
                "staff"    to s.staff,
            )
        } else error("Error ${response.code()}")
    }

    override suspend fun getCurrentUser(): Result<User> = runCatching {
        val response = api.getProfile()
        if (response.isSuccessful) {
            val user = response.body()!!.toDomain()
            val role = prefs.getString("user_role", "reader")
            user.copy(isStaff = user.isStaff || role == "staff")
        } else error("Error ${response.code()}")
    }
}