package com.example.scheduloai.navigation

import com.example.scheduloai.R

sealed class Screen(val route: String, val title: String, val icon: Int?) {
    object Habits : Screen("HabitScreen", "Habits", R.drawable.habit_icon)
    object Goals : Screen("GoalScreen", "Goals", R.drawable.goal_icon)
    object Schedule : Screen("ScheduleScreen", "Weekly Schedule", R.drawable.week_icon)
    object Settings: Screen("SettingScreen", "Settings", R.drawable.settings_icon)
}

