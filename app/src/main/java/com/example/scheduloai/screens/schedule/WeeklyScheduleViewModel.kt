package com.example.scheduloai.screens.schedule

import android.annotation.SuppressLint
import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scheduloai.data.entity.WeeklyTask
import com.example.scheduloai.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject
import com.example.scheduloai.utils.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import java.util.Locale

@HiltViewModel
class WeeklyScheduleViewModel @Inject constructor(
    private val repository: AppRepository,
    application: Application): ViewModel() {

    private val _selectedDayIndex = MutableStateFlow<Int>(0)
    val selectedDayIndex: StateFlow<Int> = _selectedDayIndex

    private val _dailyTasks = MutableStateFlow<List<WeeklyTask>>(emptyList())
    val dailyTasks: StateFlow<List<WeeklyTask>> = _dailyTasks

    @SuppressLint("StaticFieldLeak")
    private val context = application.applicationContext

    init {
        viewModelScope.launch {
            loadTasksForDay(_selectedDayIndex.value)
//            resetTasksIfMonday()
            checkAndResetWeeklySchedule()
        }
    }

    fun onDayIndexSelected(dayIndex: Int) {
        _selectedDayIndex.value = dayIndex
        loadTasksForDay(dayIndex)
    }

    fun loadTasksForDay(dayIndex: Int) {
        viewModelScope.launch {
            val tasks = repository.getAllTaskByDate(dayIndex).first()
            Log.d("ReminderScheduler", "loadTasksForDay: Number of tasks: ${tasks.size}")
            _dailyTasks.value = tasks
        }
    }


    // insert
    fun addTask(task: WeeklyTask){
        viewModelScope.launch {
            repository.addTask(task)
            loadTasksForDay(selectedDayIndex.value)
        }
    }

    // update task complete status
    fun toggleGoalCompletion(task: WeeklyTask){
        viewModelScope.launch {
            val newValue = !task.isCompleted
            repository.updateTask(task.copy(isCompleted = newValue))
            loadTasksForDay(selectedDayIndex.value)
        }
    }

    // updateTask
    fun updateTask(task: WeeklyTask, newTitle: String, newDescription: String? = null){
        viewModelScope.launch {
            repository.updateTask(task.copy(title = newTitle, description = newDescription ))
            loadTasksForDay(selectedDayIndex.value)
        }
    }

    // delete
    fun deleteTask(task: WeeklyTask){
        viewModelScope.launch {
            repository.deleteTask(task)
            loadTasksForDay(selectedDayIndex.value)
        }
    }

    suspend fun taskOverlaps(dayIndex: Int, startTime: Int, endTime: Int): Boolean {
        return repository.hasOverlappingTask(dayIndex, startTime, endTime)
    }

    // Automatically Reset Database Weekly
    fun checkAndResetWeeklySchedule() {
        val context = context
        val today = LocalDate.now()
        val currentDayOfWeek = today.dayOfWeek.toString()
        val resetDay = UserPreferences.getResetDay(context)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Automatic")
        val lastResetDate = UserPreferences.getLastResetDate(context)
        val autoResetWeeklyTasksState = UserPreferences.getAutoResetWeeklyTasksState(context)
        // Check if today is the reset day and the last reset was not today


        if(autoResetWeeklyTasksState){   // only if auto reset is ON
            if (currentDayOfWeek.toLowerCase(Locale.ROOT) == resetDay.value.toLowerCase(Locale.ROOT) && lastResetDate != today) {
                viewModelScope.launch {
                    repository.restDatabase()
                    UserPreferences.saveLastResetDate(context, today)
                }
            }
        }
    }

    // Manually Reset Database
    fun resetWeeklySchedule() {
        viewModelScope.launch {
            repository.restDatabase()
            loadTasksForDay(dayIndex = _selectedDayIndex.value)
        }
    }


}