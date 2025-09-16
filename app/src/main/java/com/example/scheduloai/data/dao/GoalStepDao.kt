package com.example.scheduloai.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.scheduloai.data.entity.Step
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalStepDao {
    // Insert a single step
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertStep(step: Step)

    // Insert multiple steps
    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertSteps(steps: List<Step>)

    // Get all steps for a specific goal
    @Query("SELECT * FROM step_info WHERE goalId = :goalId")
    fun getStepsForGoal(goalId: Int): Flow<List<Step>>

    // Update an existing step
    @Update
    suspend fun updateStep(step: Step)

    // Update only the completion status of a step
    @Query("UPDATE step_info SET isCompleted = :isCompleted WHERE stepId = :stepId")
    suspend fun updateStepCompletion(stepId: Int, isCompleted: Boolean)

    // Delete a single step
    @Delete
    suspend fun deleteStep(step: Step)

    // Delete all steps for a goal (optional, if not using onDelete = CASCADE)
    @Query("DELETE FROM step_info WHERE goalId = :goalId")
    suspend fun deleteStepsByGoalId(goalId: Int)
}