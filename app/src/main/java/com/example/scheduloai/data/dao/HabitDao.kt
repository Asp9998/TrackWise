package com.example.scheduloai.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.scheduloai.data.entity.Habit
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun addHabit(habit: Habit)

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Query("DELETE FROM habit_details WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: Int)

    @Query("SELECT * FROM habit_details WHERE id = :habitId")
    suspend fun getHabitById(habitId: Int): Habit?

    @Query("SELECT * FROM habit_details")
    fun getAllHabits(): Flow<List<Habit>>

    //  Get habits that are active on a given date
    @Query("""
        SELECT * FROM habit_details
        WHERE start_date <= :date
        AND (end_date IS NULL OR end_date >= :date)
    """)
    suspend fun getHabitsActiveOn(date: String): List<Habit>
}