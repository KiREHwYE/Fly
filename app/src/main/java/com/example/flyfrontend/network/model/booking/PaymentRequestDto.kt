package com.example.flyfrontend.network.model.booking

import kotlinx.serialization.Serializable

@Serializable
data class PaymentRequestDto(
    val bookingId: Long,
    val paymentMethod: String
)