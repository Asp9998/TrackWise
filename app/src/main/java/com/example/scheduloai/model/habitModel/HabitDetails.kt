package com.example.scheduloai.model.habitModel

data class HabitDetails(
    val title: String,
    val emoji: String,
    val description: String? = null,
    val type: String? = null,

    val repeat: String? = null,

    val goalNumber: Int,
    val goalUnit: String,

    val startOn: String? = null,
    val endOn: String? = null,

    val notificationTime: String? = null,

    val color: Int? = null
)