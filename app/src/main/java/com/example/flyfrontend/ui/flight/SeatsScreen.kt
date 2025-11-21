package com.example.flyfrontend.ui.flight

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flyfrontend.Constants
import com.example.flyfrontend.network.model.flight.SeatDto
import com.example.flyfrontend.ui.booking.BookingViewModel
import com.example.flyfrontend.ui.common.FlyButton
import com.example.flyfrontend.ui.theme.Background
import com.example.flyfrontend.ui.theme.BodySize
import com.example.flyfrontend.ui.theme.FlyTextStyle
import com.example.flyfrontend.ui.theme.HeadingSize
import com.example.flyfrontend.ui.theme.MagicGreen
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatsScreen(
    flightId: Long,
    onBack: () -> Unit,
    flightViewModel: FlightViewModel,
    bookingViewModel: BookingViewModel = hiltViewModel()
) {
    val seats by flightViewModel.seats.collectAsStateWithLifecycle()
    val loading by flightViewModel.loading.collectAsStateWithLifecycle()

    val booking by bookingViewModel.booking.collectAsStateWithLifecycle()
    val payment by bookingViewModel.payment.collectAsStateWithLifecycle()
    val bookingLoading by bookingViewModel.loading.collectAsStateWithLifecycle()

    val messageFlow = bookingViewModel.message
    val context = LocalContext.current

    var selectedSeatId by remember { mutableStateOf<Long?>(null) }
    var showPaymentSheet by remember { mutableStateOf(false) }

    val paymentOptions = listOf("CARD", "CASH", "APPLE_PAY")
    var selectedPaymentMethod by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(flightId) {
        flightViewModel.loadSeats(flightId)
    }

    LaunchedEffect(messageFlow) {
        messageFlow.collectLatest { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    // Если оплата прошла успешно
    LaunchedEffect(payment) {
        payment?.let {
            Toast.makeText(context, "Оплата успешно выполнена!", Toast.LENGTH_LONG).show()
            showPaymentSheet = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors().copy(containerColor = Background),
                title = { Text("Выберите место") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = Background
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (seats.isEmpty() && loading == false) {
                Text(
                    text = "Нет доступных мест",
                    style = FlyTextStyle.heading(HeadingSize.Sm1),
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyVerticalGrid(
                    contentPadding = Constants.Dimens.mediumPads,
                    columns = GridCells.Adaptive(minSize = 120.dp),
                    verticalArrangement = Constants.Dimens.smallArrangement,
                    horizontalArrangement = Constants.Dimens.smallArrangement,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(seats) { seat ->
                        val isSelected = selectedSeatId == seat.id
                        SeatItem(
                            seat = seat,
                            selected = isSelected,
                            onClick = {
                                if (seat.available) selectedSeatId = seat.id
                            }
                        )
                    }
                }
            }

            FlyButton(
                text = "Забронировать",
                enabled = selectedSeatId != null && (loading == false && bookingLoading == false),
                onClick = {
                    bookingViewModel.createBooking(flightId, listOfNotNull(selectedSeatId), {flightViewModel.loadSeats(flightId)})
                    showPaymentSheet = true
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(Constants.Dimens.mediumPads)
            )

            if ((loading == true && seats.isEmpty()) || bookingLoading) {
                CircularProgressIndicator(
                    color = MagicGreen,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    if (showPaymentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaymentSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Constants.Dimens.mediumPads),
                verticalArrangement = Constants.Dimens.mediumArrangement
            ) {
                Text(
                    text = "Выберите способ оплаты",
                    style = FlyTextStyle.heading(HeadingSize.Sm1),
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                )

                paymentOptions.forEach { method ->
                    Card(
                        onClick = {
                            selectedPaymentMethod = method
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = if (selectedPaymentMethod == method)
                                MagicGreen.copy(alpha = 0.15f)
                            else Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                when (method) {
                                    "CARD" -> "Картой"
                                    "CASH" -> "Наличными"
                                    "APPLE_PAY" -> "Apple Pay"
                                    else -> method
                                },
                                style = FlyTextStyle.body(BodySize.Md1)
                            )

                            if (selectedPaymentMethod == method) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MagicGreen
                                )
                            }
                        }
                    }
                }

                FlyButton(
                    text = "Подтвердить",
                    onClick = {
                        booking?.let {
                            bookingViewModel.payBooking(it.id, selectedPaymentMethod!!)
                        }
                        flightViewModel.loadSeats(flightId)
                        showPaymentSheet = false
                    },
                    modifier = Modifier.padding(top = 16.dp).fillMaxWidth(),
                    enabled = !bookingLoading
                )

                FlyButton(
                    text = "Отмена",
                    onClick = { showPaymentSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !bookingLoading,
                    background = Color.White,
                    textColor = Color.Black
                )
            }
        }
    }
}


@Composable
private fun SeatItem(
    seat: SeatDto,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .shadow(
                elevation = 4.dp,
                shape = Constants.Shapes.smallShape
            )
            .size(100.dp, 70.dp)
            .clip(Constants.Shapes.smallShape)
            .clickable(onClick = onClick)
            .background(if (selected) Color.LightGray else Color.White),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(seat.seatNumber)
        Spacer(Modifier.height(4.dp))
        Text(if (seat.available) "Available" else "Taken", style = MaterialTheme.typography.bodySmall)
    }
}