package com.example.scheduloai.reminderWorkSpace

import com.example.scheduloai.data.dao.ReminderDao
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType
import javax.inject.Inject

class ReminderRepository @Inject constructor(private val reminderDao: ReminderDao) {


    suspend fun insertReminder(reminder: Reminder) = reminderDao.insertReminder(reminder)

    suspend fun deleteReminder(id: Int, type: ReminderType) = reminderDao.deleteReminder(id, type)

    suspend fun deleteReminderByType(type: ReminderType) = reminderDao.deleteReminderByType(type)

    suspend fun getAllReminders(): List<Reminder> = reminderDao.getAllReminders()

    suspend fun getReminderByIdAndType(id: Int, type: ReminderType) = reminderDao.getReminderByIdAndType(id, type)
}