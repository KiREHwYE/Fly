package com.example.flyfrontend.network.model.booking

import kotlinx.serialization.Serializable

@Serializable
data class BookingRequestDto(
    val flightId: Long,
    val seatIds: List<Long>
)