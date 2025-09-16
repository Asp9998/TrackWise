package com.example.scheduloai.reminderWorkSpace

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.example.scheduloai.data.ApplicationDatabase
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType
import com.example.scheduloai.utils.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object ReminderDayScheduler {


    @RequiresApi(Build.VERSION_CODES.S)
    fun scheduleAllReminderForToday(context: Context) {
        try {
            CoroutineScope(Dispatchers.IO).launch {
                val dao = ApplicationDatabase.getInstance(context).reminderDao()
                val reminders = dao.getAllReminders()

                // Cancel previously scheduled alarms
                MasterAlarmScheduler.cancelMasterAlarm(context)

                val habitReminderEnabled = UserPreferences.getHabitReminderState(context)
                val goalReminderEnabled = UserPreferences.getGoalReminderState(context)
                val taskReminderEnabled = UserPreferences.getScheduleReminderState(context)

                val today = LocalDate.now().toString() // Format: "2025-08-06"
                val usedTimes = mutableSetOf<LocalTime>()
                val nowMillis = System.currentTimeMillis()


                // Filter only today's reminders
                val remindersForToday = reminders.filter { reminder ->
                    when (reminder.type) {
                        ReminderType.TASK -> taskReminderEnabled && reminder.date == today
                        ReminderType.HABIT -> habitReminderEnabled
                        ReminderType.GOAL -> goalReminderEnabled
                    }
                }

                remindersForToday.forEach { reminder ->

                    val triggerTime = calculateTriggerTime(reminder, usedTimes)
                    val triggerMillis = triggerTime?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()

                    if (triggerMillis != null) {
                        if (triggerMillis > nowMillis) {
                            scheduleSingleReminder(context, reminder, triggerMillis)
                        } else {
                            Log.d("ReminderScheduler", "Skipping reminder: ${reminder.title}, triggerTime has passed or is null.")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("ReminderScheduler", "FATAL ERROR scheduling reminders", e)
        }
    }



    fun calculateTriggerTime(reminder: Reminder, usedTimes: MutableSet<LocalTime>): LocalDateTime? {
        return when (reminder.type) {
            ReminderType.HABIT -> {
                Log.d("ReminderScheduler", "Parsing HABIT -> ${reminder.title}, raw time: ${reminder.triggerTime}")
                val parsedTime = parseSafeTime(reminder.triggerTime)
                parsedTime?.let { LocalDateTime.of(LocalDate.now(), it) }

            }

            ReminderType.GOAL -> {
                var time: LocalTime
                do {
                    val randomHour = (9..17).random() // 9 AM to 5 PM
                    val randomMinute = listOf(0, 3, 5, 8, 10, 14, 15, 20, 19, 22, 25, 27, 30, 32, 34, 36, 38, 40, 43, 45, 47, 49, 51, 52, 54, 56, 58).random()
                    time = LocalTime.of(randomHour, randomMinute)
                } while (time in usedTimes)
                usedTimes.add(time)
                LocalDateTime.of(LocalDate.now(), time)
            }

            ReminderType.TASK -> {
                if (reminder.triggerTime != null && reminder.notifyBefore != null) {
                    val baseTime = LocalTime.parse(reminder.triggerTime)
                    val adjustedTime = baseTime.minusMinutes(reminder.notifyBefore.toLong())
                    LocalDateTime.of(LocalDate.now(), adjustedTime)
                } else null
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun scheduleSingleReminder(context: Context, reminder: Reminder, triggerMills: Long) {
        val intent = Intent(context, SingleReminderReceiver::class.java).apply {
            putExtra("reminder_id", reminder.id)
            putExtra("title", reminder.title)
        }

        val requestCode = reminder.id
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerMillis = triggerMills

        // ✅ Logging scheduled reminder info
        val formattedTime = Instant.ofEpochMilli(triggerMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))

        Log.d("ReminderScheduler", "Scheduled Reminder: '${reminder.title}' at $formattedTime")

        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent

            )
            Log.d("ReminderScheduler", "Final Scheduled Reminder: '${reminder.title}' at $formattedTime")

        } else {
            // Fallback: use setWindow or setRepeating or notify user to grant permission
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
            Log.d("ReminderScheduler", "skipped Scheduled Reminder: '${reminder.title}' at $formattedTime")

        }
    }

    private fun parseSafeTime(timeStr: String?): LocalTime? {
        return try {
            timeStr?.let { LocalTime.parse(it) }
        } catch (e: Exception) {
            null
        }
    }

    fun cancelSingleReminder(context: Context, reminder: Reminder) {
        val intent = Intent(context, SingleReminderReceiver::class.java).apply {
            putExtra("reminder_id", reminder.id)
            putExtra("title", reminder.title)
        }

        val requestCode = reminder.id
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)

        Log.d("ReminderScheduler", "Cancelled Reminder: '${reminder.title}' (ID: ${reminder.id})")
    }

}

