package com.example.flyfrontend.network.model.booking

import com.example.flyfrontend.network.model.flight.FlightDto
import kotlinx.serialization.Serializable

@Serializable
data class BookingDto(
    val id: Long,
    val userId: Long,
    val flight: FlightDto,
    val bookingTime: String,
    val status: String
)