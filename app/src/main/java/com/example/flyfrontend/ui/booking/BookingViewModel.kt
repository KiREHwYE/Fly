package com.example.flyfrontend.ui.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flyfrontend.network.model.booking.BookingDto
import com.example.flyfrontend.network.model.booking.BookingRequestDto
import com.example.flyfrontend.network.model.booking.PaymentDto
import com.example.flyfrontend.network.model.booking.PaymentRequestDto
import com.example.flyfrontend.repository.BookingRepository
import com.example.flyfrontend.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val repo: BookingRepository
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _booking = MutableStateFlow<BookingDto?>(null)
    val booking: StateFlow<BookingDto?> = _booking.asStateFlow()

    private val _payment = MutableStateFlow<PaymentDto?>(null)
    val payment: StateFlow<PaymentDto?> = _payment.asStateFlow()

    private val _paidBookings = MutableStateFlow<List<BookingDto>>(emptyList())
    val paidBookings: StateFlow<List<BookingDto>> = _paidBookings.asStateFlow()

    private val _pendingBookings = MutableStateFlow<List<BookingDto>>(emptyList())
    val pendingBookings: StateFlow<List<BookingDto>> = _pendingBookings.asStateFlow()

    private val _message = MutableSharedFlow<String>(replay = 1)
    val message = _message.asSharedFlow()


    fun createBooking(flightId: Long, seatIds: List<Long>, extraAction: () -> Unit = {}) {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.createBooking(BookingRequestDto(flightId, seatIds))) {
                is ApiResult.Success -> {
                    _booking.value = res.data
                    extraAction()
                    _message.emit("Билет забронирован")
                }
                is ApiResult.Error -> _message.emit(res.message ?: "Failed to create booking")
            }
            _loading.value = false
        }
    }

    fun payBooking(bookingId: Long, paymentMethod: String) {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.pay(PaymentRequestDto(bookingId, paymentMethod))) {
                is ApiResult.Success -> {
                    _payment.value = res.data
                    _message.emit("Билет куплен")
                    loadPaidBookings()
                    loadPendingBookings()
                }
                is ApiResult.Error -> _message.emit(res.message ?: "Payment failed")
            }
            _loading.value = false
        }
    }

    fun loadPaidBookings() {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.getPaidBookings()) {
                is ApiResult.Success -> _paidBookings.value = res.data
                is ApiResult.Error -> _message.emit(res.message ?: "Failed to load paid bookings")
            }
            _loading.value = false
        }
    }

    fun loadPendingBookings() {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.getPendingBookings()) {
                is ApiResult.Success -> _pendingBookings.value = res.data
                is ApiResult.Error -> _message.emit(res.message ?: "Failed to load pending bookings")
            }
            _loading.value = false
        }
    }

    fun cancelBooking(id: Long) {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.cancelPendingBooking(id)) {
                is ApiResult.Success -> {
                    _booking.value = res.data
                    _message.emit("Booking cancelled")
                    loadPendingBookings()
                }
                is ApiResult.Error -> _message.emit(res.message ?: "Failed to cancel booking")
            }
            _loading.value = false
        }
    }
}
