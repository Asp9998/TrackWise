package com.example.scheduloai.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "habit_status",
    primaryKeys = ["habitId", "date"],
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.Companion.CASCADE
        )
    ],
    indices = [Index(value = ["habitId"])]
)
data class HabitStatus(
    val habitId: Int,
    val date: String,
    val isCompleted: Boolean = false,
    var completedCount: Int = 0
)