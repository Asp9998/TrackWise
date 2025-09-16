package com.example.scheduloai.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.scheduloai.data.entity.WeeklyTask
import kotlinx.coroutines.flow.Flow

@Dao
interface WeeklyScheduleDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun addTask(task: WeeklyTask)

    @Update
    suspend fun updateTask(task: WeeklyTask)

    @Delete
    suspend fun deleteTask(task: WeeklyTask)

    @Query("DELETE FROM task_details WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Int)

    @Query("DELETE FROM task_details")
    suspend fun deleteAllTasks()

    // get task by id
    @Query("SELECT * FROM task_details WHERE Id = :taskId")
    suspend fun getTaskById(taskId: Int) : WeeklyTask?

    // get task by day and start time
    @Query("SELECT * FROM task_details WHERE day_index = :dayIndex AND start_time = :startTime")
    suspend fun getTaskByDayAndStartTime(dayIndex: Int, startTime: Int): WeeklyTask?

    // get overlapping task
//    @Query("""
//    SELECT * FROM task_details
//    WHERE day_index = :dayIndex
//    AND NOT (end_time <= :startTime OR start_time >= :endTime)
//    LIMIT 1
//""")
//    suspend fun getOverlappingTask(
//        dayIndex: Int,
//        startTime: Int,
//        endTime: Int
//    ): WeeklyTask?

    @Query("""
    SELECT * FROM task_details
    WHERE day_index = :dayIndex
    AND (
        (:endTime > :startTime AND NOT (end_time <= :startTime OR start_time >= :endTime))
        OR
        (:endTime <= :startTime AND NOT (end_time <= :startTime AND start_time >= :endTime))
    )
    LIMIT 1
""")
    suspend fun getOverlappingTask(
        dayIndex: Int,
        startTime: Int,
        endTime: Int
    ): WeeklyTask?

    // get all task for same date
    @Query("SELECT * FROM task_details WHERE day_index = :dayIndex")
    fun getAllTaskByDate(dayIndex: Int) : Flow<List<WeeklyTask>>

    // get all completed task
    @Query("SELECT * FROM task_details WHERE is_completed = 1")
    fun getAllCompletedTask() : Flow<List<WeeklyTask>>

    @Query("SELECT * FROM task_details")
    suspend fun getAllTasksOnce(): List<WeeklyTask>

}