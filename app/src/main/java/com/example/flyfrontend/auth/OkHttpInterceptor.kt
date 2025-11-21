package com.example.flyfrontend.auth

import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class OkHttpAuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {

        val token = runBlocking { tokenManager.tokenFlow.map { it }.firstOrNull() }


        val request = if (!token.isNullOrBlank()) {
            chain.request().newBuilder()
                .addHeader("X-Auth-Token", "Bearer $token")
                .build()
        } else chain.request()


        return chain.proceed(request)
    }
}