package com.example.scheduloai.model.goalModel

import androidx.room.Embedded
import androidx.room.Relation
import com.example.scheduloai.data.entity.Goal
import com.example.scheduloai.data.entity.Step

data class GoalWithSteps(

    @Embedded val goal: Goal,

    @Relation(
        parentColumn = "id",
        entityColumn = "goalId"
    )

    val steps: List<Step>
)
