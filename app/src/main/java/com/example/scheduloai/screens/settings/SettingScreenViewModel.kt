package com.example.scheduloai.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scheduloai.utils.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SettingScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    val theme = UserPreferences.getTheme(context)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Automatic")

    val startOfTheWeek = UserPreferences.getResetDay(context)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Sunday")


    val defaultTimeFormat = UserPreferences.getTimeFormat(context)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "12 Hour")


    val habitReminderState = UserPreferences.getHabitReminderState(context)

    val goalReminderState = UserPreferences.getGoalReminderState(context)

    val scheduleReminderState = UserPreferences.getScheduleReminderState(context)

    val autoResetWeeklyTasksState = UserPreferences.getAutoResetWeeklyTasksState(context)


    fun setTheme(newTheme: String) {
        UserPreferences.saveTheme(context, newTheme)
    }

    fun saveStartOfTheWeek(newDay: String){
        UserPreferences.saveResetDay(context, newDay)
    }

    fun saveDefaultTimeFormat(newFormat: String){
        UserPreferences.saveTimeFormat(context, newFormat)
    }

    fun saveHabitReminderState(newState: Boolean){
        UserPreferences.saveHabitReminderState(context, newState)
    }

    fun saveGoalReminderState(newState: Boolean){
        UserPreferences.saveGoalReminderState(context, newState)
    }

    fun saveScheduleReminderState(newState: Boolean){
        UserPreferences.saveScheduleReminderState(context, newState)
    }

    fun saveAutoResetWeeklyTasksState(newState: Boolean){
        UserPreferences.saveAutoResetWeeklyTasksState(context, newState)
    }

}