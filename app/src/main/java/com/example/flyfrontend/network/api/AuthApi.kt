package com.example.flyfrontend.network.api

import com.example.flyfrontend.network.model.user.JwtResponse
import com.example.flyfrontend.network.model.user.LoginRequest
import com.example.flyfrontend.network.model.user.UserDto
import com.example.flyfrontend.network.model.user.UserRegistrationRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

class AuthApi @Inject constructor(
    private val client: HttpClient,
    private val baseUrl: String
) {
    private fun url(path: String) = "${baseUrl.trimEnd('/')}/${path.trimStart('/')}"


    suspend fun register(request: UserRegistrationRequest): HttpResponse {
        return client.post(url("/api/users/register")) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }


    suspend fun login(request: LoginRequest): JwtResponse {
        return client.post(url("/api/users/login")) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getMe(): UserDto {
        return client.get(url("/api/users/me")) {
            contentType(ContentType.Application.Json)
        }.body()
    }
}