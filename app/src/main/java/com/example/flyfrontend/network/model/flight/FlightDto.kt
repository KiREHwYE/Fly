package com.example.flyfrontend.network.model.flight

import kotlinx.serialization.Serializable

@Serializable
data class FlightDto(
    val id: Long,
    val airline: String,
    val departureAirportCode: String,
    val departureAirportName: String,
    val arrivalAirportCode: String,
    val arrivalAirportName: String,
    val departureTime: String, // ISO_LOCAL_DATE_TIME
    val arrivalTime: String,
    val durationSeconds: Long,
    val price: Double // BigDecimal serialized as string — safer: use String and parse to BigDecimal locally
)