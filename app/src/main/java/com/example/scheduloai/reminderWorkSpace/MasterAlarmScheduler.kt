package com.example.scheduloai.reminderWorkSpace

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.scheduloai.data.ApplicationDatabase
import java.util.Calendar
import kotlin.jvm.java

object MasterAlarmScheduler {

    fun scheduleMasterAlarm(context: Context) {

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, MasterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, 1001, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 5)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(Calendar.getInstance())) add(Calendar.DATE, 1)
        }

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    suspend fun cancelMasterAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val dao = ApplicationDatabase.getInstance(context).reminderDao()

        try {
            val reminders = dao.getAllReminders()

            reminders.forEach { reminder ->
                val intent = Intent(context, SingleReminderReceiver::class.java)
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    reminder.id,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                pendingIntent?.let {
                    alarmManager.cancel(it)
//                    Log.d("ReminderScheduler", "Cancelled: ${reminder.title}")
                }
            }
        } catch (e: Exception) {
            Log.e("ReminderScheduler", "Error cancelling reminders: ${e.message}", e)
        }
    }


}