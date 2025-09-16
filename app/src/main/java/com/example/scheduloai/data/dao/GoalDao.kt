package com.example.scheduloai.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.scheduloai.data.entity.Goal
import com.example.scheduloai.model.goalModel.GoalWithSteps
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    // Insert a single goal
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertGoal(goal: Goal)

    // Insert multiple goals
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertGoals(goals: List<Goal>)

    // Get all goals
    @Query("SELECT * FROM goal_details")
    fun getAllGoals(): Flow<List<Goal>>

    // Get a goal by ID
    @Query("SELECT * FROM goal_details WHERE id = :goalId")
    suspend fun getGoalById(goalId: Int): Goal?

    // Update a goal
    @Update
    suspend fun updateGoal(goal: Goal)

    // Delete a goal
    @Delete
    suspend fun deleteGoal(goal: Goal)

    // Clear all goals
    @Query("DELETE FROM goal_details")
    suspend fun deleteAllGoals()


    // get goal status
    @Query("SELECT status FROM GOAL_DETAILS WHERE id = :goalId ")
    fun getGoalStatusById(goalId: Int) : Boolean

    // --- Goal + Steps (Relations) ---

    // Get all goals with their steps
    @Transaction
    @Query("SELECT * FROM goal_details")
    fun getAllGoalsWithSteps(): Flow<List<GoalWithSteps>>

    // Get a specific goal with its steps
    @Transaction
    @Query("SELECT * FROM goal_details WHERE id = :goalId")
    suspend fun getGoalWithSteps(goalId: Int): GoalWithSteps?

    // Optional: Reactive stream (Flow) for all goals with steps
    @Transaction
    @Query("SELECT * FROM goal_details")
    fun observeAllGoalsWithSteps(): Flow<List<GoalWithSteps>>


}