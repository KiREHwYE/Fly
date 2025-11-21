package com.example.flyfrontend

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

object Constants {

    object Dimens {
        val smallArrangement = Arrangement.spacedBy(8.dp)
        val mediumArrangement = Arrangement.spacedBy(12.dp)
        val largeArrangement = Arrangement.spacedBy(16.dp)

        val mediumPads = PaddingValues(12.dp)
        val largePads = PaddingValues(16.dp)
    }

    object Shapes {
        val smallShape = RoundedCornerShape(8.dp)
    }
}