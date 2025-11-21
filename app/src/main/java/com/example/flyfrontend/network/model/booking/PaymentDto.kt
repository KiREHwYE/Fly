package com.example.flyfrontend.network.model.booking

import kotlinx.serialization.Serializable

@Serializable
data class PaymentDto(
    val id: Long,
    val bookingId: Long,
    val amount: Double,
    val paymentMethod: String,
    val status: String,
    val paimentTime: String? = null
)