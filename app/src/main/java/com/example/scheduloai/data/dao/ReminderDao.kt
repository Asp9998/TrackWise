package com.example.scheduloai.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType

@Dao
interface ReminderDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertReminder(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE id = :id AND type = :type")
    suspend fun deleteReminder(id: Int, type: ReminderType)

    @Query("DELETE FROM reminders WHERE type = :type")
    suspend fun deleteReminderByType(type: ReminderType)

    @Query("SELECT * FROM reminders")
    suspend fun getAllReminders(): List<Reminder>

    @Query("SELECT * FROM reminders WHERE id = :id AND type = :type")
    suspend fun getReminderByIdAndType(id: Int, type: ReminderType): Reminder
}