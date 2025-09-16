package com.example.scheduloai.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goal_details")
data class Goal(

    @PrimaryKey
    val id: Int,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "priority")
    val priority: String,

    @ColumnInfo(name = "deadline")
    val deadline: String,

    @ColumnInfo(name = "status")
    val isCompleted: Boolean

)