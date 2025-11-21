package com.example.flyfrontend.repository

import com.example.flyfrontend.auth.TokenManager
import com.example.flyfrontend.network.api.AuthApi
import com.example.flyfrontend.network.model.user.JwtResponse
import com.example.flyfrontend.network.model.user.LoginRequest
import com.example.flyfrontend.network.model.user.UserDto
import com.example.flyfrontend.network.model.user.UserRegistrationRequest
import com.example.flyfrontend.utils.ApiResult
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) {

    suspend fun register(request: UserRegistrationRequest): ApiResult<UserRegistrationRequest> =
        withContext(Dispatchers.IO) {
            try {
                val response = authApi.register(request)
                if (response.status.value in 200..299) {
                    ApiResult.Success(request)
                } else {
                    val text = response.bodyAsText()
                    ApiResult.Error(text)
                }
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }


    suspend fun login(request: LoginRequest): ApiResult<JwtResponse> =
        withContext(Dispatchers.IO) {
            try {
                val jwt = authApi.login(request)
                // save token
                tokenManager.saveToken(jwt.token)
                ApiResult.Success(jwt)
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }

    suspend fun getProfile(): ApiResult<UserDto> =
        withContext(Dispatchers.IO) {
            try {
                val user = authApi.getMe()
                ApiResult.Success(user)
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }

    suspend fun logout() {
        tokenManager.clearToken()
    }

    suspend fun hasValidToken(): Boolean = withContext(Dispatchers.IO) {
        val token = tokenManager.getToken()
        !token.isNullOrBlank()
    }

    val hasTokenFlow: Flow<Boolean> = tokenManager.tokenFlow
        .map { !it.isNullOrBlank() }

    suspend fun waitForToken(): Boolean =
        tokenManager.tokenFlow
            .map { !it.isNullOrBlank() }
            .first()
}