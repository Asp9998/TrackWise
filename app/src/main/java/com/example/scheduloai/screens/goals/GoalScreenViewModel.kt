package com.example.scheduloai.screens.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scheduloai.data.entity.Goal
import com.example.scheduloai.model.goalModel.GoalWithSteps
import com.example.scheduloai.data.entity.Step
import com.example.scheduloai.repository.AppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class GoalScreenViewModel @Inject constructor(private val appRepository: AppRepository)
    : ViewModel()
{

    // Expose all goals with their steps as a StateFlow for UI
    private val _allGoalsWithSteps = appRepository.getAllGoalsWithSteps()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allGoalsWithSteps: StateFlow<List<GoalWithSteps>> = _allGoalsWithSteps


    private val _selectedGoalWithSteps = MutableStateFlow<GoalWithSteps?>(null)
    val selectedGoalWithSteps: StateFlow<GoalWithSteps?> = _selectedGoalWithSteps.asStateFlow()

    // Draft step list
    private val _draftSteps = MutableStateFlow<List<Step>>(emptyList())
    val draftSteps = _draftSteps.asStateFlow()

    // Selected goal for editing
    private val _selectedGoal = MutableStateFlow<GoalWithSteps?>(null)
    val selectedGoal: StateFlow<GoalWithSteps?> = _selectedGoal.asStateFlow()

    // Draft step list function

    private var currentDraftStepOrder = 1


    fun selectGoal(goalId: Int) {
        viewModelScope.launch {
            _selectedGoalWithSteps.value = null
            val goal = appRepository.getGoalWithSteps(goalId)
            if (goal != null) {
                _selectedGoalWithSteps.value = goal
            }
        }
    }

    fun selectGoalOverlay(goalId: Int) {
        viewModelScope.launch {
            val goal = appRepository.getGoalWithSteps(goalId)
            if (goal != null) {
                _selectedGoalWithSteps.value = goal
            }
        }
    }

    fun setSelectedGoalForEditing(goal: GoalWithSteps) {
        _selectedGoal.value = goal
    }

    fun resetDraftSteps() {
        currentDraftStepOrder = 1
        _draftSteps.value = emptyList()
    }

    fun addStepToDraft(title: String) {
        val step = Step(
            stepId = 0,           // Let Room auto-generate later
            goalId = UUID.randomUUID().hashCode(),          // Temporary
            title = title,
            isCompleted = false,
            stepOrder = currentDraftStepOrder++
        )
        _draftSteps.value = _draftSteps.value + step
    }

    fun removeStepFromDraft(stepOrderToRemove: Int) {
        val updatedSteps = _draftSteps.value
            .filterNot { it.stepOrder == stepOrderToRemove } // remove the step
            .sortedBy { it.stepOrder } // ensure order
            .mapIndexed { index, step ->
                step.copy(stepOrder = index + 1) // reassign new stepOrder
            }

        _draftSteps.value = updatedSteps
        currentDraftStepOrder = updatedSteps.size + 1

    }

    // Add or update a goal
    fun saveGoal(goal: Goal) {
        viewModelScope.launch {
            appRepository.insertGoal(goal)
        }
    }

    // Delete a goal
    fun deleteGoal(goal: Goal) {
        viewModelScope.launch {
            appRepository.deleteGoal(goal)
        }
    }

    fun saveStepList(goalId: Int, steps: List<Step>) {
        viewModelScope.launch {
            val stepsWithGoalId = steps.map {
                it.copy(goalId = goalId, stepId = 0) // stepId = 0 lets Room auto-generate
            }
            appRepository.insertSteps(stepsWithGoalId)
            resetDraftSteps()
        }
    }

    // toggle Step completion status
    fun toggleStepCompletion(step: Step) {
        viewModelScope.launch {
            val updatedStep = step.copy(isCompleted = !step.isCompleted)
            appRepository.updateStep(updatedStep)

            // Check if all steps of the goal are completed
            val allSteps = appRepository.getStepsForGoal(step.goalId).first()
            val allCompleted = allSteps.all { it.isCompleted }

            // Update goal's isCompleted field accordingly
            val goal = appRepository.getGoalById(step.goalId)
            if (goal != null && goal.isCompleted != allCompleted) {
                val updatedGoal = goal.copy(isCompleted = allCompleted)
                appRepository.updateGoal(updatedGoal)
            }

            // Refresh selected goal (for UI reactivity)
            selectGoalOverlay(step.goalId)
        }
    }

}