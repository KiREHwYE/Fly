package com.example.flyfrontend.network.model.flight

import kotlinx.serialization.Serializable

@Serializable
data class FlightSearchRequestDto(
    val from: String,
    val to: String,
    val date: String // YYYY-MM-DD
)