package com.example.flyfrontend.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)

enum class BodySize {
    Sm1, Md1, Lg1
}

enum class HeadingSize {
    Sm1, Md1
}

object FlyTextStyle {
    fun body(
        bodySize: BodySize,
        fontWeight: FontWeight = FontWeight.Normal
    ): TextStyle {
        return when(bodySize) {
            BodySize.Sm1 -> TextStyle(
                fontWeight = fontWeight,
                fontSize = 14.sp,
                fontFamily = FontFamily.SansSerif
            )
            BodySize.Md1 -> TextStyle(
                fontWeight = fontWeight,
                fontSize = 16.sp,
                fontFamily = FontFamily.SansSerif
            )
            BodySize.Lg1 -> TextStyle(
                fontWeight = fontWeight,
                fontSize = 18.sp,
                fontFamily = FontFamily.SansSerif
            )
        }
    }

    fun heading(
        headingSize: HeadingSize
    ): TextStyle {
        return when(headingSize) {
            HeadingSize.Sm1 -> TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
                fontFamily = FontFamily.SansSerif
            )
            HeadingSize.Md1 -> TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 30.sp,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}