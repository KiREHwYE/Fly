package com.example.flyfrontend.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flyfrontend.Constants
import com.example.flyfrontend.ui.auth.AuthViewModel
import com.example.flyfrontend.ui.booking.BookingViewModel
import com.example.flyfrontend.ui.common.FlyButton
import com.example.flyfrontend.ui.flight.TicketCard
import com.example.flyfrontend.ui.theme.Background
import com.example.flyfrontend.ui.theme.BodySize
import com.example.flyfrontend.ui.theme.FlyTextStyle
import com.example.flyfrontend.ui.theme.HeadingSize
import com.example.flyfrontend.ui.theme.MagicGreen
import com.example.flyfrontend.ui.theme.Secondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel,
    viewModel: BookingViewModel = hiltViewModel()
) {
    val profile by authViewModel.user.collectAsStateWithLifecycle()
    val paidBookings by viewModel.paidBookings.collectAsStateWithLifecycle()
    val pendingBookings by viewModel.pendingBookings.collectAsStateWithLifecycle()

    var selected by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        authViewModel.loadProfile()
        viewModel.loadPaidBookings()
        viewModel.loadPendingBookings()
    }

    var showPaymentSheet by remember { mutableStateOf(false) }

    val paymentOptions = listOf("CARD", "CASH", "APPLE_PAY")
    var selectedPaymentMethod by remember { mutableStateOf<String?>(null) }

    var selectedBookingId: Long? by remember { mutableStateOf(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors().copy(
                    containerColor = Background
                ),
                actions = {
                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(Constants.Shapes.smallShape)
                            .clickable {
                                authViewModel.logout()
                                onLogout()
                            }
                            .background(Color.White)
                            .padding(Constants.Dimens.mediumPads),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Constants.Dimens.smallArrangement
                    ) {
                        Text(
                            text = "Выйти",
                            style = FlyTextStyle.body(BodySize.Sm1),
                            color = Color.Black
                        )

                        Icon(
                            imageVector = Icons.AutoMirrored.Default.Logout,
                            contentDescription = null,
                            tint = Color.Black
                        )
                    }
                },
                title = {
                    Text(
                        text = "Профиль",
                        style = FlyTextStyle.heading(HeadingSize.Sm1),
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                })
        },
        containerColor = Background
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(
                    top = 12.dp,
                    start = 12.dp,
                    end = 12.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(Constants.Shapes.smallShape)
                    .background(Color.White)
                    .padding(PaddingValues(
                        start = 12.dp,
                        top = 12.dp,
                        end = 12.dp
                    )),
                verticalArrangement = Constants.Dimens.mediumArrangement,
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Constants.Dimens.mediumArrangement
                ) {
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Background),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier
                                .size(60.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f, false),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Constants.Dimens.mediumArrangement
                    ) {
                        Text(
                            text = profile?.username ?: "No username",
                            style = FlyTextStyle.body(BodySize.Lg1, FontWeight.Bold),
                            color = Color.Black
                        )

                        Text(
                            text = buildAnnotatedString {
                                withStyle(FlyTextStyle.body(BodySize.Sm1).copy(color = Secondary).toSpanStyle()) {
                                    append("Почта: ")
                                }
                                withStyle(FlyTextStyle.body(BodySize.Sm1, FontWeight.Bold).copy(color = Color.Black).toSpanStyle()) {
                                    append(profile?.email ?: "No email")
                                }
                            },
                            style = FlyTextStyle.body(BodySize.Sm1),
                            color = Secondary
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Column(
                        modifier = Modifier
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selected = 0
                                }
                            }
                            .width(IntrinsicSize.Max),
                        verticalArrangement = Constants.Dimens.mediumArrangement,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Мои билеты",
                            style = FlyTextStyle.body(BodySize.Sm1),
                            color = Color.Black
                        )

                        Box(
                            modifier = Modifier
                                .height(2.dp)
                                .fillMaxWidth()
                                .background(if (selected == 0) MagicGreen else Color.Unspecified)
                        )
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(
                        modifier = Modifier
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    selected = 1
                                }
                            }
                            .width(IntrinsicSize.Max),
                        verticalArrangement = Constants.Dimens.mediumArrangement,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Ждут оплаты",
                            style = FlyTextStyle.body(BodySize.Sm1),
                            color = Color.Black
                        )

                        Box(
                            modifier = Modifier
                                .height(2.dp)
                                .fillMaxWidth()
                                .background(if (selected == 1) MagicGreen else Color.Unspecified)
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(
                    vertical = 12.dp
                ),
                verticalArrangement = Constants.Dimens.mediumArrangement
            ) {
                if (selected == 0) {
                    items(paidBookings, key = { it.id }) { booking ->
                        TicketCard(
                            flight = booking.flight,
                            onClick = {
//                            onFlightClick(flight.id)
                            }
                        )
                    }
                } else if (selected == 1) {
                    items(pendingBookings, key = { it.id }) { booking ->
                        TicketCard(
                            flight = booking.flight,
                            onClick = {
                                selectedBookingId = booking.id
                                showPaymentSheet = true
//                            onFlightClick(flight.id)
                            }
                        )
                    }
                }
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
                        selectedBookingId?.let {
                            viewModel.payBooking(it, selectedPaymentMethod!!)
                        }
                        showPaymentSheet = false
                    },
                    modifier = Modifier.padding(top = 16.dp).fillMaxWidth(),
                    enabled = true
                )

                FlyButton(
                    text = "Отменить бронь",
                    onClick = {
                        selectedBookingId?.let {
                            viewModel.cancelBooking(it)
                        }
                        showPaymentSheet = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = true,
                    background = Color.White,
                    textColor = Color.Black
                )
            }
        }
    }
}