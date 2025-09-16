package com.example.scheduloai.screens.habits

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scheduloai.model.habitModel.CalendarDay
import com.example.scheduloai.data.entity.Habit
import com.example.scheduloai.data.entity.HabitStatus
import com.example.scheduloai.repository.AppRepository
import com.example.scheduloai.utils.toLocalDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import javax.inject.Inject

@HiltViewModel
class HabitsScreenViewModel @Inject constructor(
    private val appRepository: AppRepository,
) : ViewModel() {

    // -------------------------
    // UI State
    // -------------------------

    // main

    private val _habits = MutableStateFlow<List<Habit>>(emptyList())
    val habits: StateFlow<List<Habit>> = _habits.asStateFlow()

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _counts = MutableStateFlow<Map<Pair<Int, String>, Int>>(emptyMap())
    val counts: StateFlow<Map<Pair<Int, String>, Int>> = _counts.asStateFlow()

    // Selected habit for editing
    private val _selectedHabit = MutableStateFlow<Habit?>(null)
    val selectedHabit: StateFlow<Habit?> = _selectedHabit.asStateFlow()

    private val _habitStatus = MutableStateFlow<List<HabitStatus>>(emptyList())
    private val _habitsForDate = MutableStateFlow<List<Habit>>(emptyList())

    // -------------------------
    // Init
    // -------------------------

    init {
        observeStatusesForSelectedDate()
        setSelectedDate(_selectedDate.value)
        loadHabitsInitially(_selectedDate.value)
    }

    // -------------------------
    // Habit Logic
    // -------------------------


    fun addHabit(habit: Habit) {
        viewModelScope.launch {
            appRepository.addHabit(habit)
            loadHabitsByDate(selectedDate.value)
        }
    }
    fun updateHabit(habit: Habit) {
        viewModelScope.launch {
            appRepository.updateHabit(habit)
            loadHabitsByDate(selectedDate.value)
        }
    }


    fun setSelectedHabitForEditing(habit: Habit) {
        _selectedHabit.value = habit
    }

    fun deleteHabitById(habitId: Int, selectedDate: LocalDate) {
        viewModelScope.launch {
            appRepository.deleteHabitById(habitId)
            loadHabitsByDate(selectedDate)
        }
    }

    // -------------------------
    // Status Logic
    // -------------------------

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeStatusesForSelectedDate() {
        viewModelScope.launch {
            _selectedDate.flatMapLatest { date ->
                appRepository.getStatusesByDate(date.toString())
            }.collect { statuses ->
                _habitStatus.value = statuses
            }
        }
    }

    fun updateStatus(habitId: Int, currentDate: LocalDate, newStatus: Boolean){
        viewModelScope.launch {
            val date = currentDate
            val currentStatus = appRepository.getStatusForHabitByDate(habitId, date.toString())
            if (currentStatus != null) {
                appRepository.updateStatus(
                    currentStatus.copy(isCompleted = newStatus)
                )
            } else {
                appRepository.insertStatus(
                    HabitStatus(habitId = habitId, date = date.toString(), isCompleted = true)
                )
            }
        }
    }

    suspend fun updateCount(habitId: Int, date: LocalDate, newCount: Int) {
        val dateString = date.toString()

        // Check if we already have a record for this habit/date
        val existing = appRepository.getCountNullable(habitId, dateString)

        if (existing == null) {
            // First ever interaction with this habit/date → insert instead of update
            appRepository.insertStatus(HabitStatus(
                habitId = habitId,
                date = date.toString(),
                completedCount = 1
            ))
        } else {
            // Update existing
            appRepository.updateCount(habitId, dateString, newCount)
        }

        // Mark habit as completed or not
        val isCompleted = newCount >= 1
        updateStatus(habitId, date, isCompleted)

        val updatedCount = appRepository.getCount(habitId, dateString).firstOrNull() ?: 0
        // Update UI state immediately without waiting for DB emission
        val key = habitId to dateString
        _counts.update { it + (key to updatedCount) }

        // Optionally refresh habits for this date
        loadHabitsByDate(date)
    }


    fun startTrackingCount(habitId: Int, date: LocalDate) {
        val key = habitId to date.toString()
        viewModelScope.launch {
            appRepository.getCount(habitId, date.toString()).collect { value ->
                Log.d("VIEWMODEL", "Collected value for $key = $value")
                _counts.update { it + (key to value) }
            }
        }
    }


    // -------------------------
    // Helpers for UI
    // -------------------------

    fun getCalendarUi(): List<CalendarDay> {
        val today = LocalDate.now()
        val selected = _selectedDate.value
        val allDates = generateCalendarDays()

        return allDates.map { date ->
            CalendarDay(
                date = date,
                isToday = date == today,
                isSelected = date.toString() == selected.toString(),
                isCompleted = _habitStatus.value.any {
                    it.date == date.toString() && it.isCompleted
                }
            )
        }
    }

    fun setSelectedDate(date: LocalDate) {
        _selectedDate.value = date
        fetchHabitsForSelectedDate(date.toString())
    }

    private fun fetchHabitsForSelectedDate(date: String) {
        viewModelScope.launch {
            val habits = appRepository.getHabitsActiveOn(date)
            _habitsForDate.value = habits
        }
    }


    fun loadHabitsByDate(date: LocalDate) {
        viewModelScope.launch {
            val habits = appRepository.getHabitsActiveOn(date.toString())
            _habits.value = habits
        }
    }


    // ------------------------------------------------------




    fun getCountFor(habitId: Int, date: LocalDate): StateFlow<Int> {
        val habit = habits.value.find { it.id == habitId } ?: return MutableStateFlow(0)

        return counts.map { countMap ->
            when (habit.repeat) {
                "Every Week" -> {
                    val weekRange = getCurrentWeeklyPeriod(habit.startDate.toLocalDate(), date)
                    generateDateRange(weekRange.start, weekRange.endInclusive).maxOfOrNull { day ->
                        countMap[habitId to day.toString()] ?: 0
                    } ?: 0
                }

                "Every Month" -> {
                    val monthRange = getCurrentMonthlyPeriod(habit.startDate.toLocalDate(), date)
                    generateDateRange(
                        monthRange.start,
                        monthRange.endInclusive
                    ).maxOfOrNull { day ->
                        countMap[habitId to day.toString()] ?: 0
                    } ?: 0
                }

                else -> {
                    countMap[habitId to date.toString()] ?: 0
                }
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    }

    fun getCurrentWeeklyPeriod(startDate: LocalDate, currentDate: LocalDate): ClosedRange<LocalDate> {
        val daysSinceStart = ChronoUnit.DAYS.between(startDate, currentDate).toInt()
        val weeksSinceStart = daysSinceStart / 7
        val periodStart = startDate.plusWeeks(weeksSinceStart.toLong())
        val periodEnd = periodStart.plusDays(6)
        return periodStart..periodEnd
    }

    fun getCurrentMonthlyPeriod(startDate: LocalDate, currentDate: LocalDate): ClosedRange<LocalDate> {
        var periodStart = startDate
        while (periodStart.plusMonths(1) <= currentDate) {
            periodStart = periodStart.plusMonths(1)
        }
        val periodEnd = periodStart.plusMonths(1).minusDays(1)
        return periodStart..periodEnd
    }

    fun generateDateRange(start: LocalDate, end: LocalDate): List<LocalDate> {
        return generateSequence(start) { it.plusDays(1) }
            .takeWhile { it <= end }
            .toList()
    }

    fun getHabitPeriodRange(habit: Habit, currentDate: LocalDate): List<LocalDate> {
        val range = when (habit.repeat) {
            "Every Week" -> getCurrentWeeklyPeriod(habit.startDate.toLocalDate(), currentDate)
            "Every Month" -> getCurrentMonthlyPeriod(habit.startDate.toLocalDate(), currentDate)
            else -> currentDate..currentDate
        }
        return generateDateRange(range.start, range.endInclusive)
    }



    suspend fun updateCountSilently(habitId: Int, date: LocalDate, newCount: Int) {
        appRepository.updateCount(habitId, date.toString(), newCount)
        val isCompleted = newCount >= 1
        updateStatus(habitId = habitId, currentDate = date, newStatus = isCompleted)

        val key = habitId to date.toString()
        val updatedCount = appRepository.getCount(habitId, date.toString()).firstOrNull() ?: 0
        _counts.update { it + (key to updatedCount) }
    }

    fun refreshCurrentDay(currentDate: LocalDate) {
        viewModelScope.launch {
            loadHabitsByDate(currentDate)
        }
    }


    fun loadHabitsInitially(date: LocalDate) {
        viewModelScope.launch {
            // 1️⃣ Load the habits that are “active” on this date
            val habits = appRepository.getHabitsActiveOn(date.toString())
            _habits.value = habits

            // 2️⃣ Figure out which dates we need to load statuses for
            val allDatesToLoad = mutableSetOf<LocalDate>()
            allDatesToLoad += date   // always include the selected date

            habits.forEach { habit ->
                when (habit.repeat) {
                    "Every Week" -> {
                        val weekRange = getCurrentWeeklyPeriod(
                            habit.startDate.toLocalDate(),
                            date
                        )
                        allDatesToLoad += generateDateRange(
                            weekRange.start,
                            weekRange.endInclusive
                        )
                    }
                    "Every Month" -> {
                        val monthRange = getCurrentMonthlyPeriod(
                            habit.startDate.toLocalDate(),
                            date
                        )
                        allDatesToLoad += generateDateRange(
                            monthRange.start,
                            monthRange.endInclusive
                        )
                    }
                    // DAILY and CUSTOM don’t need extra dates
                }
            }

            // 3️⃣ Bulk‑fetch each date’s statuses and update your counts map
            allDatesToLoad.forEach { d ->
                val statusList = appRepository
                    .getStatusesByDate(d.toString())
                    .firstOrNull()
                    .orEmpty()

                // Here’s your helper that merges this date’s statuses into _counts
                updateCountsWithStatus(statusList)
            }
        }
    }

    /** Merges the given date’s statuses into your in‑memory counts map */
    private fun updateCountsWithStatus(statusList: List<HabitStatus>) {
        // Build a Map<Pair<habitId, dateString>, count>
        val newEntries = statusList
            .associate { status ->
                (status.habitId to status.date) to status.completedCount
            }

        // Merge into your existing _counts StateFlow
        _counts.update { existing ->
            existing + newEntries
        }
    }


    // Helping function for - get count

    suspend fun getMaxCountInRange(habitId: Int, dates: List<LocalDate>): Int {
        return dates.maxOfOrNull { date ->
            appRepository.getCount(habitId, date.toString()).firstOrNull() ?: 0
        } ?: 0
    }

    suspend fun getDateOfMaxCount(habitId: Int, dates: List<LocalDate>): LocalDate {
        return dates.maxByOrNull { date ->
            appRepository.getCount(habitId, date.toString()).firstOrNull() ?: 0
        } ?: dates.first()
    }


}
