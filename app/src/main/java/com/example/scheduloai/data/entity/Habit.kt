package com.example.scheduloai.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_details")
data class Habit(

    @PrimaryKey
    val id: Int,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "icon")
    val icon: String,

    @ColumnInfo(name = "repeat")
    val repeat: String,

    @ColumnInfo(name = "color")
    val color: Long = 0xFF4CAF50,

    @ColumnInfo(name = "start_date")
    val startDate: String,

    @ColumnInfo(name = "end_date")
    val endDate: String? = null,

    @ColumnInfo(name = "reminder_time")
    val reminderTime: String,

    @ColumnInfo(name = "custom_days")
    val listOfCustomDay: Set<String>

)