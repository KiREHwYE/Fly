package com.example.flyfrontend.network.api

import com.example.flyfrontend.network.model.flight.FlightDto
import com.example.flyfrontend.network.model.flight.FlightSearchRequestDto
import com.example.flyfrontend.network.model.flight.SeatDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import javax.inject.Inject


class FlightApi @Inject constructor(
    private val client: HttpClient,
    private val baseUrl: String
) {
    private fun url(path: String) = "${baseUrl.trimEnd('/')}/${path.trimStart('/')}"

    suspend fun getAllFlights(): List<FlightDto> {
        return client.get(url("/api/flights")) {
            accept(ContentType.Application.Json)
        }.body()
    }

    suspend fun searchFlights(request: FlightSearchRequestDto): List<FlightDto> {
        return client.post(url("/api/flights/search")) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getAvailableSeats(flightId: Long): List<SeatDto> {
        return client.get(url("/api/flights/$flightId/seats")) {
            accept(ContentType.Application.Json)
        }.body()
    }
}