package com.example.flyfrontend.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val message: String? = null
)