package com.example.scheduloai

import android.app.Application
import com.example.scheduloai.reminderWorkSpace.MasterAlarmScheduler.scheduleMasterAlarm
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ScheduloAIApplication: Application(){
    override fun onCreate() {
        super.onCreate()
        scheduleMasterAlarm(applicationContext)
    }
}