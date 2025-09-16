package com.example.scheduloai.model.habitModel

import java.time.LocalDate

data class CalendarDay(
    val date: LocalDate,
    val isCompleted: Boolean = false,
    val isToday: Boolean = false,
    val isSelected: Boolean = false,
    val count: Double = 0.0
)