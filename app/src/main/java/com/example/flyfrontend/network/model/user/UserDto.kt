package com.example.flyfrontend.network.model.user

import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: Long = 0,
    val username: String,
    val email: String
)