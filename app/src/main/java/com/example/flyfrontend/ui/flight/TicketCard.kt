package com.example.flyfrontend.ui.flight

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.flyfrontend.Constants
import com.example.flyfrontend.network.model.flight.FlightDto
import com.example.flyfrontend.ui.theme.BodySize
import com.example.flyfrontend.ui.theme.FlyTextStyle
import com.example.flyfrontend.ui.theme.HeadingSize
import com.example.flyfrontend.utils.durationBetween
import com.example.flyfrontend.utils.toRussianShortDate
import com.example.flyfrontend.utils.toTimeHm

@Composable
fun TicketCard(
    flight: FlightDto,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(Constants.Shapes.smallShape)
            .fillMaxWidth()
            .clickable {
                onClick()
            }
            .background(Color.White)
            .padding(Constants.Dimens.largePads)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = flight.airline,
                style = FlyTextStyle.body(BodySize.Sm1),
                color = Color.Black
            )

            Text(
                text = "Прямой рейс",
                style = FlyTextStyle.body(BodySize.Sm1),
                color = Color.Black
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = flight.departureTime.toTimeHm(),
                style = FlyTextStyle.heading(HeadingSize.Md1),
                color = Color.Black
            )

            Text(
                text = flight.departureAirportCode + " · · · · · · · " + flight.arrivalAirportCode,
                style = FlyTextStyle.body(BodySize.Sm1),
                color = Color.Black
            )

            Text(
                text = flight.arrivalTime.toTimeHm(),
                style = FlyTextStyle.heading(HeadingSize.Md1),
                color = Color.Black
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = flight.departureTime.toRussianShortDate(),
                style = FlyTextStyle.body(BodySize.Sm1),
                color = Color.LightGray
            )

            Text(
                text = "Duration " + durationBetween(flight.departureTime, flight.arrivalTime),
                style = FlyTextStyle.body(BodySize.Sm1),
                color = Color.LightGray
            )

            Text(
                text = flight.arrivalTime.toRussianShortDate(),
                style = FlyTextStyle.body(BodySize.Sm1),
                color = Color.LightGray
            )
        }
    }
}