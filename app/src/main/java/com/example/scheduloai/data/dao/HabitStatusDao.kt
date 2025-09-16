package com.example.scheduloai.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.scheduloai.data.entity.HabitStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitStatusDao {

    // Insert habit_Status
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertHabitStatus(status: HabitStatus)

    // Update habit_Status
    @Update
    suspend fun updateHabitStatus(status: HabitStatus)

    // get all habit's status for selected habit and selected date
    @Query("Select * FROM habit_status WHERE habitId = :habitId AND date = :date")
    suspend fun getHabitStatusForSelectedDateAndHabit(habitId: Int, date: String): HabitStatus?


    // get all habits' status for specific date whether completed or not
    @Query("SELECT * FROM habit_status WHERE date = :date")
    fun getStatusesByDate(date: String): Flow<List<HabitStatus>>


    // Get all statuses of a specific habit
    @Query("SELECT * FROM habit_status WHERE habitId = :habitId ORDER BY date ASC")
    fun getStatusesForHabit(habitId: String): Flow<List<HabitStatus>>

    // Get all dates where the habit was tracked (completed or not)
    @Query("SELECT date FROM habit_status WHERE habitId = :habitId ORDER BY date ASC")
    suspend fun getTrackedDatesForHabit(habitId: String): List<String>

    // get count
    @Query("SELECT completedCount From habit_status WHERE habitId = :habitId AND date = :date")
    fun getCount (habitId: Int, date: String) : Flow<Int>

    @Query("SELECT completedCount FROM habit_status WHERE habitId = :habitId AND date = :date")
    suspend fun getCountOnce(habitId: Int, date: String): Int?

    // update count
    @Query("UPDATE habit_status SET completedCount = :newCount WHERE habitId = :habitId AND date = :date")
    suspend fun updateCompletedCount(habitId: Int, date: String, newCount: Int)


    @Query("SELECT * FROM habit_status WHERE date BETWEEN :startDate AND :endDate")
    fun getStatusesBetweenDates(startDate: String, endDate: String): Flow<List<HabitStatus>>

}