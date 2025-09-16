package com.example.scheduloai.repository

import com.example.scheduloai.data.dao.GoalDao
import com.example.scheduloai.data.dao.GoalStepDao
import com.example.scheduloai.data.dao.HabitDao
import com.example.scheduloai.data.dao.HabitStatusDao
import com.example.scheduloai.data.dao.WeeklyScheduleDao
import com.example.scheduloai.data.entity.Goal
import com.example.scheduloai.model.goalModel.GoalWithSteps
import com.example.scheduloai.data.entity.Step
import com.example.scheduloai.data.entity.Habit
import com.example.scheduloai.data.entity.HabitStatus
import com.example.scheduloai.data.entity.WeeklyTask
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppRepository @Inject constructor(
    private val habitDao: HabitDao,
    private val habitStatusDao: HabitStatusDao,
    private val goalDao: GoalDao,
    private val goalStepDao: GoalStepDao,
    private val weeklyScheduleDao: WeeklyScheduleDao
) {

    // ------------------------------
    // Habit Operations
    // ------------------------------

    suspend fun addHabit(habit: Habit) = habitDao.addHabit(habit)
    suspend fun updateHabit(habit: Habit) = habitDao.updateHabit(habit)
    suspend fun deleteHabitById(habitId: Int) = habitDao.deleteHabitById(habitId)

    // Get Active habits
    suspend fun getHabitsActiveOn(date: String): List<Habit> =
        habitDao.getHabitsActiveOn(date)

    // ------------------------------
    // HabitStatus Operations
    // ------------------------------

    suspend fun insertStatus(status: HabitStatus) = habitStatusDao.insertHabitStatus(status)

    suspend fun updateStatus(status: HabitStatus) = habitStatusDao.updateHabitStatus(status)

    suspend fun getStatusForHabitByDate(habitId: Int, date: String): HabitStatus? =
        habitStatusDao.getHabitStatusForSelectedDateAndHabit(habitId, date)


    fun getStatusesByDate(date: String): Flow<List<HabitStatus>> =
        habitStatusDao.getStatusesByDate(date)


    fun getCount(habitId: Int, date: String): Flow<Int> {
        return habitStatusDao.getCount(habitId, date)
            .map { it.toInt() } // return 0 if null
    }

    // For checking existence
    suspend fun getCountNullable(habitId: Int, date: String): Int? {
        return habitStatusDao.getCountOnce(habitId, date)?.toInt()
    }

    suspend fun updateCount(habitId: Int, date: String, newCount: Int){
        habitStatusDao.updateCompletedCount(habitId, date, newCount)
    }


    // ------------------------------
    // Goal And Step Operations
    // ------------------------------


    // Goals

    fun getAllGoalsWithSteps(): Flow<List<GoalWithSteps>> = goalDao.getAllGoalsWithSteps()
    suspend fun getGoalById(id: Int): Goal? = goalDao.getGoalById(id)
    suspend fun getGoalWithSteps(id: Int): GoalWithSteps? = goalDao.getGoalWithSteps(id)
    suspend fun insertGoal(goal: Goal) = goalDao.insertGoal(goal)
    suspend fun updateGoal(goal: Goal) = goalDao.updateGoal(goal)
    suspend fun deleteGoal(goal: Goal) = goalDao.deleteGoal(goal)

    // Steps

    suspend fun insertSteps(steps: List<Step>) = goalStepDao.insertSteps(steps)
    fun getStepsForGoal(goalId: Int): Flow<List<Step>> = goalStepDao.getStepsForGoal(goalId)
    suspend fun updateStep(step: Step) = goalStepDao.updateStep(step)

    // ------------------------------
    // Weekly Schedule Operations
    // ------------------------------

    suspend fun addTask(task: WeeklyTask) = weeklyScheduleDao.addTask(task)
    suspend fun updateTask(task: WeeklyTask) = weeklyScheduleDao.updateTask(task)
    suspend fun deleteTask(task: WeeklyTask) = weeklyScheduleDao.deleteTask(task)
    suspend fun restDatabase() = weeklyScheduleDao.deleteAllTasks()

    suspend fun hasOverlappingTask(dayIndex: Int, startTime: Int, endTime: Int): Boolean {
        return weeklyScheduleDao.getOverlappingTask(dayIndex, startTime, endTime) != null
    }

    fun getAllTaskByDate(dayIndex: Int): Flow<List<WeeklyTask>> = weeklyScheduleDao.getAllTaskByDate(dayIndex)


}
