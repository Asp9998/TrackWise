package com.example.scheduloai.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "task_details")
data class WeeklyTask(

    @PrimaryKey
    val id: Int = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String?,

    @ColumnInfo(name = "day_index")
    val dayIndex: Int,

    @ColumnInfo(name = "start_time")
    val startTime: Int,

    @ColumnInfo(name = "end_time")
    val endTime: Int,

    @ColumnInfo(name = "remind_before")
    val remindBefore: Int,

    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: String,
)