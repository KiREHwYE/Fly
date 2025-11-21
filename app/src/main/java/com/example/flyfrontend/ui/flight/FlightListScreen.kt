package com.example.flyfrontend.ui.flight

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flyfrontend.Constants
import com.example.flyfrontend.ui.common.FlyButton
import com.example.flyfrontend.ui.theme.Background
import com.example.flyfrontend.ui.theme.BodySize
import com.example.flyfrontend.ui.theme.FlyTextStyle
import com.example.flyfrontend.ui.theme.HeadingSize
import com.example.flyfrontend.ui.theme.MagicGreen
import com.example.flyfrontend.ui.theme.Secondary
import kotlinx.coroutines.flow.collectLatest
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightListScreen(
    viewModel: FlightViewModel,
    onFlightClick: (flightId: Long) -> Unit,
    onProfile: () -> Unit,
) {
    val flights by viewModel.flights.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val messageFlow = viewModel.message

    LaunchedEffect(Unit) {
        viewModel.loadAllFlights()
    }

    LaunchedEffect(messageFlow) {
        messageFlow.collectLatest { msg ->
            // show or log message
            println("Flight message: $msg")
        }
    }

    var search by remember { mutableStateOf(false) }
    var showingSearch by remember { mutableStateOf(false) }

    BackHandler {
        if (showingSearch) {
            viewModel.loadAllFlights()
            showingSearch = false
        }
        return@BackHandler
    }

    val departureState = rememberTextFieldState()
    val arrivaleState = rememberTextFieldState()
    val datePickerState = rememberDatePickerState()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors().copy(
                    containerColor = Background
                ),
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clip(Constants.Shapes.smallShape)
                            .clickable {
                                search = !search
                            }
                            .background(Color.White)
                            .padding(Constants.Dimens.mediumPads),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = Color.Black
                        )
                    }

                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(Constants.Shapes.smallShape)
                            .clickable {
                                onProfile()
                            }
                            .background(Color.White)
                            .padding(Constants.Dimens.mediumPads),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Constants.Dimens.smallArrangement
                    ) {
                        Text(
                            text = "Профиль",
                            style = FlyTextStyle.body(BodySize.Sm1),
                            color = Color.Black
                        )

                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = Color.Black
                        )
                    }
                },
                title = {
                    Text(
                        text = "Билеты",
                        style = FlyTextStyle.heading(HeadingSize.Sm1),
                        color = Color.Black
                    )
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
            Column(
                verticalArrangement = Constants.Dimens.mediumArrangement
            ) {
                if (search) {
                    Box(
                        modifier = Modifier
                            .padding(Constants.Dimens.mediumPads)
                    ) {
                        Search(
                            departureState = departureState,
                            arrivaleState = arrivaleState,
                            datePickerState = datePickerState,
                            onSearch = { from, to, date ->
                                viewModel.searchFlights(from, to, date)
                                showingSearch = true
                            }
                        )
                    }
                }
                if (flights.isEmpty() && loading == false) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Билеты не найдены :(",
                            style = FlyTextStyle.body(BodySize.Lg1),
                            color = Color.Black,
                            modifier = Modifier
//                                .align(Alignment.Center)
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = Constants.Dimens.mediumPads,
                        verticalArrangement = Constants.Dimens.mediumArrangement
                    ) {
                        items(flights, key = { it.id }) { flight ->
                            TicketCard(
                                flight = flight,
                                onClick = {
                                    onFlightClick(flight.id)
                                }
                            )
                        }
                    }
                }
            }

            if (flights.isEmpty() && loading == true) {
                CircularProgressIndicator(
                    color = MagicGreen,
                    modifier = Modifier
                        .align(Alignment.Center)
                )
            }
        }
    }
}

@Composable
fun Search(
    departureState: TextFieldState,
    arrivaleState: TextFieldState,
    datePickerState: DatePickerState,
    onSearch: (from: String, to: String, date: LocalDate) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val selectedDateText = datePickerState.selectedDateMillis?.let {
        dateFormat.format(Date(it))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(Constants.Shapes.smallShape)
            .background(Color.White)
            .padding(Constants.Dimens.largePads),
        verticalArrangement = Constants.Dimens.mediumArrangement,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BasicTextField(
            state = departureState,
            textStyle = FlyTextStyle.body(BodySize.Sm1),
            modifier = Modifier
                .fillMaxWidth(),
            decorator = { innerTextField ->
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (departureState.text.isEmpty()) {
                        Text(
                            text = "Город отправления",
                            style = FlyTextStyle.body(BodySize.Sm1),
                            color = Secondary
                        )
                    }
                    innerTextField()
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Secondary)
        )

        BasicTextField(
            state = arrivaleState,
            textStyle = FlyTextStyle.body(BodySize.Sm1),
            modifier = Modifier
                .fillMaxWidth(),
            decorator = { innerTextField ->
                Box(
                    modifier = Modifier
                        .padding(vertical = 12.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (arrivaleState.text.isEmpty()) {
                        Text(
                            text = "Город прибытия",
                            style = FlyTextStyle.body(BodySize.Sm1),
                            color = Secondary
                        )
                    }
                    innerTextField()
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Secondary)
        )

        BasicTextField(
            state = arrivaleState,
            textStyle = FlyTextStyle.body(BodySize.Sm1),
            modifier = Modifier
                .fillMaxWidth(),
            decorator = { innerTextField ->
                Row(
                    modifier = Modifier
                        .pointerInput(Unit) {
                            detectTapGestures {
                                showDatePicker = !showDatePicker
                            }
                        }
                        .padding(vertical = 12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Constants.Dimens.mediumArrangement
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = Secondary
                    )

                    Text(
                        text = selectedDateText ?: "Дата вылета",
                        style = FlyTextStyle.body(BodySize.Sm1),
                        color = if (selectedDateText == null) Secondary else Color.Black,
                        modifier = Modifier
                    )
                }
            }
        )

        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    Button(onClick = { showDatePicker = false }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        FlyButton(
            text = "Найти",
            enabled = departureState.text.isNotEmpty() && arrivaleState.text.isNotEmpty() && selectedDateText != null,
            onClick = {
                onSearch(
                    departureState.text.toString(),
                    arrivaleState.text.toString(),
                    LocalDate.parse(selectedDateText)
                )
            }
        )
    }
}