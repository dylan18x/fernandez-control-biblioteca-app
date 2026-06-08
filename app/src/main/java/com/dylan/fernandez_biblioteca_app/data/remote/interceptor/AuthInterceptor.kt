package com.dylan.fernandez_biblioteca_app.data.remote.interceptor

import android.content.SharedPreferences
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val prefs: SharedPreferences
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val requestBuilder = request.newBuilder()

        // No añadir token a las rutas de autenticación pública
        val path = request.url.encodedPath
        if (!path.contains("/auth/login") && !path.contains("/auth/register")) {
            val token = prefs.getString("access_token", null)
            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
        }

        return chain.proceed(requestBuilder.build())
    }
}