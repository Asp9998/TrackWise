package com.example.scheduloai.reminderWorkSpace

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MasterBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            MasterAlarmScheduler.scheduleMasterAlarm(context)
        }
    }
}