package com.example.flyfrontend.network.model.user

import kotlinx.serialization.Serializable

@Serializable
data class JwtResponse(
    val token: String
)