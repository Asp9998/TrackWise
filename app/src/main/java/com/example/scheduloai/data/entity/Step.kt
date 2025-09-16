package com.example.scheduloai.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "step_info",
    foreignKeys = [ForeignKey(
        entity = Goal::class,
        parentColumns = ["id"],
        childColumns = ["goalId"],
        onDelete = ForeignKey.Companion.CASCADE
    )
    ])
data class Step(

    @PrimaryKey(autoGenerate = true)
    val stepId: Int = 0,

    @ColumnInfo(index = true)
    val goalId: Int,

    val title: String,
    val isCompleted: Boolean = false,
    val stepOrder: Int // New field to maintain order
)