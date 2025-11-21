package com.example.flyfrontend.ui.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.flyfrontend.Constants
import com.example.flyfrontend.ui.theme.BodySize
import com.example.flyfrontend.ui.theme.FlyTextStyle
import com.example.flyfrontend.ui.theme.MagicGreen

@Composable
fun FlyButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = MagicGreen,
    textColor: Color = Color.White
) {
    Button(
        onClick = {
            onClick()
        },
        enabled = enabled,
        shape = Constants.Shapes.smallShape,
        colors = ButtonDefaults.buttonColors().copy(
            containerColor = background
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = text,
            style = FlyTextStyle.body(BodySize.Sm1),
            color = textColor
        )
    }
}