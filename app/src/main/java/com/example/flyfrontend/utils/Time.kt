package com.example.flyfrontend.utils

import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun durationBetween(departureIso: String, arrivalIso: String): String {
    val dep = LocalDateTime.parse(departureIso)
    val arr = LocalDateTime.parse(arrivalIso)
    val duration = Duration.between(dep, arr)

    val hours = duration.toHours()
    val minutes = duration.toMinutes() % 60

    return buildString {
        if (hours > 0) append("${hours}h ")
        if (minutes > 0) append("${minutes}m")
    }.trim()
}


fun String.toRussianShortDate(): String {
    val date = LocalDateTime.parse(this).toLocalDate()
    val formatter = DateTimeFormatter.ofPattern("EEE, d LLL", Locale("en"))
    return date.format(formatter).replaceFirstChar { it.titlecase(Locale("en")) }
}

fun String.toTimeHm(): String =
    LocalDateTime.parse(this).format(DateTimeFormatter.ofPattern("HH:mm"))

