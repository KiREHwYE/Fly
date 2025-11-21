package com.example.flyfrontend.ui.flight

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.flyfrontend.network.model.flight.FlightDto
import com.example.flyfrontend.network.model.flight.SeatDto
import com.example.flyfrontend.repository.FlightRepository
import com.example.flyfrontend.utils.ApiResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject


@HiltViewModel
class FlightViewModel @Inject constructor(
    private val repo: FlightRepository
) : ViewModel() {

    private val _loading: MutableStateFlow<Boolean?> = MutableStateFlow(null)
    val loading: StateFlow<Boolean?> = _loading.asStateFlow()

    private val _flights = MutableStateFlow<List<FlightDto>>(emptyList())
    val flights: StateFlow<List<FlightDto>> = _flights.asStateFlow()

    private val _seats = MutableStateFlow<List<SeatDto>>(emptyList())
    val seats: StateFlow<List<SeatDto>> = _seats.asStateFlow()

    private val _message = MutableSharedFlow<String>(replay = 1)
    val message: SharedFlow<String> = _message.asSharedFlow()

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun loadAllFlights() {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.getAllFlights()) {
                is ApiResult.Success -> {
                    _flights.value = res.data
                }
                is ApiResult.Error -> _message.emit(res.message ?: "Failed to load flights")
            }
            _loading.value = false
        }
    }

    fun searchFlights(from: String, to: String, date: LocalDate) {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.searchFlights(from.trim(), to.trim(), date.format(dateFormatter))) {
                is ApiResult.Success -> _flights.value = res.data
                is ApiResult.Error -> _message.emit(res.message ?: "Search failed")
            }
            _loading.value = false
        }
    }

    fun loadSeats(flightId: Long) {
        viewModelScope.launch {
            _loading.value = true
            when (val res = repo.getSeats(flightId)) {
                is ApiResult.Success -> _seats.value = res.data
                is ApiResult.Error -> _message.emit(res.message ?: "Failed to load seats")
            }
            _loading.value = false
        }
    }

    fun clearSeats() {
        _seats.value = emptyList()
    }
}