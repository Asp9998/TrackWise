package com.example.scheduloai.reminderWorkSpace

import android.app.Application
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType
import com.example.scheduloai.reminderWorkSpace.ReminderDayScheduler.calculateTriggerTime
import com.example.scheduloai.reminderWorkSpace.ReminderDayScheduler.scheduleSingleReminder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val app: Application,
    private val reminderRepository: ReminderRepository) : ViewModel() {

    private val _listOfReminders = mutableStateOf<List<Reminder>>(emptyList())

    @RequiresApi(Build.VERSION_CODES.S)
    fun addReminder(reminder: Reminder){
        viewModelScope.launch {
            reminderRepository.insertReminder(reminder)
            getAllReminder()

            val today = LocalDate.now().toString()
            val usedTimes = mutableSetOf<LocalTime>()
            val nowMillis = System.currentTimeMillis()


            if((reminder.type == ReminderType.TASK && reminder.date == today) ||
                reminder.type == ReminderType.HABIT
                || reminder.type == ReminderType.GOAL){

                val triggerTime = calculateTriggerTime(reminder, usedTimes)
                val triggerMillis = triggerTime?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()

                if (triggerMillis != null) {
                    if (triggerMillis > nowMillis) {
                        scheduleSingleReminder(app, reminder, triggerMillis)
                    } else {
                        Log.d("ReminderScheduler", "Skipping reminder: ${reminder.title}, triggerTime has passed or is null.")
                    }
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun deleteReminder(reminder: Reminder){
        viewModelScope.launch {
            reminderRepository.deleteReminder(id = reminder.id, type = reminder.type)
            getAllReminder()
            ReminderDayScheduler.cancelSingleReminder(app, reminder)
        }
    }

    fun deleteReminderByType(type: ReminderType){
        viewModelScope.launch {
            reminderRepository.deleteReminderByType(type)
        }
    }

    fun getAllReminder(){
        viewModelScope.launch {
            _listOfReminders.value = reminderRepository.getAllReminders()
        }
    }

    suspend fun getReminderByIdAndType(id: Int, type: ReminderType): Reminder{
        return reminderRepository.getReminderByIdAndType(id, type)
    }

    fun rescheduleAllReminders() {
        Log.d("ReminderScheduler", "rescheduleAllReminders() CALLED ✅")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            viewModelScope.launch {
                ReminderDayScheduler.scheduleAllReminderForToday(app)
            }
        }
        else {
            Log.d("ReminderScheduler", "rescheduleAllReminders() skipped due to API < 31")
        }
    }
}