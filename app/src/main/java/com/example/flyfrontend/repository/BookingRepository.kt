package com.example.flyfrontend.repository

import com.example.flyfrontend.network.api.BookingApi
import com.example.flyfrontend.network.model.booking.BookingDto
import com.example.flyfrontend.network.model.booking.BookingRequestDto
import com.example.flyfrontend.network.model.booking.PaymentDto
import com.example.flyfrontend.network.model.booking.PaymentRequestDto
import com.example.flyfrontend.utils.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepository @Inject constructor(
    private val api: BookingApi
) {

    suspend fun createBooking(request: BookingRequestDto): ApiResult<BookingDto> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.createBooking(request)
                ApiResult.Success(response)
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }

    suspend fun pay(request: PaymentRequestDto): ApiResult<PaymentDto> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.pay(request)
                ApiResult.Success(response)
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }

    suspend fun getPaidBookings(): ApiResult<List<BookingDto>> =
        withContext(Dispatchers.IO) {
            try {
                ApiResult.Success(api.getPaidBookings())
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }

    suspend fun cancelPendingBooking(id: Long): ApiResult<BookingDto> =
        withContext(Dispatchers.IO) {
            try {
                ApiResult.Success(api.cancelBooking(id))
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }

    suspend fun getPendingBookings(): ApiResult<List<BookingDto>> =
        withContext(Dispatchers.IO) {
            try {
                ApiResult.Success(api.getPendingBookings())
            } catch (t: Throwable) {
                ApiResult.Error(t.message, t)
            }
        }
}