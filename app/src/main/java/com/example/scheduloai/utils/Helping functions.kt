package com.example.scheduloai.utils

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

// string to localDate
fun String.toLocalDate(): LocalDate {
    return LocalDate.parse(this)
}

fun convertTo12HourFormat(time24: String): String {
    return try {
        val inputFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val outputFormatter = DateTimeFormatter.ofPattern("h:mm a") // 12-hour with AM/PM
        val localTime = LocalTime.parse(time24, inputFormatter)
        localTime.format(outputFormatter)
    } catch (e: Exception) {
        time24 // fallback to original if parsing fails
    }
}

fun convertDateString(inputDate: String): String {
    val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    val outputFormatter = DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)
    val date = LocalDate.parse(inputDate, inputFormatter)
    return date.format(outputFormatter)
}