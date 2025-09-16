package com.example.scheduloai.reminderWorkSpace

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.RequiresApi

class MasterReminderReceiver : BroadcastReceiver() {
    @RequiresApi(Build.VERSION_CODES.S)
    override fun onReceive(context: Context, intent: Intent?) {
        ReminderDayScheduler.scheduleAllReminderForToday(context)
    }
}