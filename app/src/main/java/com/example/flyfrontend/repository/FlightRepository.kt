package com.example.flyfrontend.repository

import com.example.flyfrontend.network.api.FlightApi
import com.example.flyfrontend.network.model.flight.FlightDto
import com.example.flyfrontend.network.model.flight.FlightSearchRequestDto
import com.example.flyfrontend.network.model.flight.SeatDto
import com.example.flyfrontend.utils.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import android.util.Log

class FlightRepository @Inject constructor(
    private val api: FlightApi
) {

    suspend fun getAllFlights(): ApiResult<List<FlightDto>> =
        withContext(Dispatchers.IO) {
            try {
                Log.d("MINE", "CALLED IN REPOSITORY")
                val response = api.getAllFlights()
                ApiResult.Success(response)
            } catch (t: Throwable) {
                Log.e("MINE", "Exception in getAllFlights: ${t.message}", t)
                ApiResult.Error(t.message, t)
            }
        }


    suspend fun searchFlights(from: String, to: String, dateIso: String): ApiResult<List<FlightDto>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.searchFlights(FlightSearchRequestDto(from, to, dateIso))
                ApiResult.Success(response)
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }

    suspend fun getSeats(flightId: Long): ApiResult<List<SeatDto>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getAvailableSeats(flightId)
                ApiResult.Success(response)
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }
}