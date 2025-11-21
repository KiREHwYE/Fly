package com.example.flyfrontend.network.api

import com.example.flyfrontend.network.model.booking.BookingDto
import com.example.flyfrontend.network.model.booking.BookingRequestDto
import com.example.flyfrontend.network.model.booking.PaymentDto
import com.example.flyfrontend.network.model.booking.PaymentRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject

class BookingApi @Inject constructor(
    private val client: HttpClient,
    private val baseUrl: String,
) {

    private fun url(path: String) = "${baseUrl.trimEnd('/')}/${path.trimStart('/')}"

    suspend fun createBooking(request: BookingRequestDto): BookingDto {
        return client.post(url("/api/bookings")) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun pay(request: PaymentRequestDto): PaymentDto {
        return client.post(url("/api/bookings/pay")) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getPaidBookings(): List<BookingDto> {
        return client.get(url("/api/bookings/paid")) {
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun cancelBooking(id: Long): BookingDto {
        return client.delete(url("/api/bookings/$id/cancel")) {
            contentType(ContentType.Application.Json)
        }.body()
    }

    suspend fun getPendingBookings(): List<BookingDto> {
        return client.get(url("/api/bookings/unpaid")) {
            contentType(ContentType.Application.Json)
        }.body()
    }
}