package com.example.scheduloai.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.scheduloai.screens.goals.GoalScreen
import com.example.scheduloai.screens.habitTemplate.HabitTemplateScreenViewModel
import com.example.scheduloai.screens.habits.HabitScreen
import com.example.scheduloai.screens.habits.HabitsScreenViewModel
import com.example.scheduloai.screens.schedule.ScheduleScreen
import com.example.scheduloai.screens.settings.SettingScreen
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import com.example.scheduloai.reminderWorkSpace.ReminderViewModel
import com.example.scheduloai.screens.goals.GoalScreenViewModel
import com.example.scheduloai.screens.schedule.WeeklyScheduleViewModel
import com.example.scheduloai.screens.settings.SettingScreenViewModel
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavigation() {

    val navController = rememberAnimatedNavController() // Use animated nav controller

    AnimatedNavHost(
        navController = navController,
        startDestination = Screen.Habits.route,
        enterTransition = { fadeIn(animationSpec = tween(0)) },
        exitTransition = { fadeOut(animationSpec = tween(0)) },
        popEnterTransition = { fadeIn(animationSpec = tween(0)) },
        popExitTransition = { fadeOut(animationSpec = tween(0)) }
    ) {

        composable(Screen.Habits.route) {
            val habitViewModel = hiltViewModel<HabitsScreenViewModel>()
            val habitTemplateViewModel = hiltViewModel<HabitTemplateScreenViewModel>()
            val reminderViewModel = hiltViewModel<ReminderViewModel>()
            HabitScreen(
                navController = navController,
                habitViewModel = habitViewModel,
                habitTemplateViewModel = habitTemplateViewModel,
                reminderViewModel = reminderViewModel
            )
        }

        composable(Screen.Goals.route) {
            val goalViewModel = hiltViewModel<GoalScreenViewModel>()
            val reminderViewModel = hiltViewModel<ReminderViewModel>()
            GoalScreen(
                navController = navController,
                goalScreenViewModel = goalViewModel,
                reminderViewModel = reminderViewModel
            )
        }

        composable(Screen.Schedule.route) {
            val scheduleViewModel = hiltViewModel<WeeklyScheduleViewModel>()
            val reminderViewModel = hiltViewModel<ReminderViewModel>()
            ScheduleScreen(
                navController = navController,
                weeklyScheduleViewModel = scheduleViewModel,
                reminderViewModel = reminderViewModel
            )
        }

        composable(Screen.Settings.route) {
            val settingScreenViewModel = hiltViewModel<SettingScreenViewModel>()
            SettingScreen(navController = navController, viewModel = settingScreenViewModel)
        }
    }
}
