package com.example.flyfrontend.network.model.flight

import kotlinx.serialization.Serializable

@Serializable
data class SeatDto(
    val id: Long,
    val seatNumber: String,
    val seatClass: String,
    val available: Boolean,
    val priceModifier: Double
)