package com.example.scheduloai.utils

import androidx.room.TypeConverter
import com.example.scheduloai.model.reminder.ReminderType

class ReminderTypeConverter {

    @TypeConverter
    fun fromReminderType(type: ReminderType): String {
        return type.name
    }

    @TypeConverter
    fun toReminderType(value: String): ReminderType {
        return ReminderType.valueOf(value)
    }
}
