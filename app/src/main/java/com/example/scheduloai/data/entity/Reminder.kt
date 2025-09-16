package com.example.scheduloai.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.scheduloai.model.reminder.ReminderType

@Entity(tableName = "reminders")
data class Reminder(

    @PrimaryKey
    val id: Int,
    val type: ReminderType, // Habit, Goal, Task
    val title: String,
    val triggerTime: String? = null,
    val notifyBefore: Int? = null, // For tasks only
    val date: String? = null   // For tasks only

)