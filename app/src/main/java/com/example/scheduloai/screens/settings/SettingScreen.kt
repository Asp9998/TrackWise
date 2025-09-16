package com.example.scheduloai.screens.settings

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.scheduloai.screens.settings.AppThemeOverlay
import com.example.scheduloai.components.BottomNavigationBar
import com.example.scheduloai.screens.settings.ContactOrFeedbackOverlay
import com.example.scheduloai.screens.settings.DefaultTimeFormatOverlay
import com.example.scheduloai.screens.settings.FAQOverlay
import com.example.scheduloai.screens.settings.StartOfTheWeekOverlay
import com.example.scheduloai.components.TopAppBar
import com.example.scheduloai.navigation.Screen
import com.example.scheduloai.utils.CustomToggleButton

@Composable
fun SettingScreen(
    navController: NavController,
    viewModel: SettingScreenViewModel = hiltViewModel()
) {

    var showAppThemeOverlay by remember { mutableStateOf(false) }
    var showStartOfTheWeekOverlay by remember { mutableStateOf(false) }
    var showDefaultTimeFormatOverlay by remember { mutableStateOf(false) }
    var showContactORFeedbackOverlay by remember {mutableStateOf(false)}
    var showFAQOverlay by remember {mutableStateOf(false)}

    val currentHabitReminderState =  viewModel.habitReminderState
    val currentGoalReminderState = viewModel.goalReminderState
    val currentScheduleReminderState = viewModel.scheduleReminderState
    val currentAutoResetWeeklyTasksState = viewModel.autoResetWeeklyTasksState

    Log.d("SharedPreferences", "SettingScreen: current value is $currentHabitReminderState")


    Scaffold(
        topBar = {
            TopAppBar(
                screenLabel = Screen.Settings.title,
                isActionIcon = false)
        },
        bottomBar = { BottomNavigationBar(navController = navController) },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            Column {


            Spacer(modifier = Modifier.height(10.dp))


                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {

                    // General Settings
                        PreferenceCategoryHeader(title = "General")

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // App Theme
                                PreferenceItemInCard(
                                    title = "App Theme",
                                    description = viewModel.theme.collectAsState().value,
                                    onClick = {
                                        showAppThemeOverlay = true
                                    }
                                )

                                CHorizontalDivider()

                                // Start of Week
                                PreferenceItemInCard(
                                    title = "Start of the Week",
                                    description = viewModel.startOfTheWeek.collectAsState().value,
                                    onClick = {
                                        showStartOfTheWeekOverlay = true
                                    }
                                )

                                CHorizontalDivider()

                                // Time Format
                                PreferenceItemInCard(
                                    title = "Default Time Format",
                                    description = viewModel.defaultTimeFormat.collectAsState().value,
                                    onClick = {
                                        showDefaultTimeFormatOverlay = true
                                    },
                                )

                                CHorizontalDivider()

                                // Automatic Week Reset
                                SwitchPreferenceItemInCard(
                                    title = "Auto Reset Weekly Tasks",
                                    description = "Automatically clear all weekly tasks on \"start of the week\" day. " +
                                            "Disable this if you prefer to reset tasks manually.",
                                    isChecked = currentAutoResetWeeklyTasksState,
                                    onValueChange = {
                                        viewModel.saveAutoResetWeeklyTasksState(!currentAutoResetWeeklyTasksState)
                                    }
                                )
                            }
                        }

                    // Notification Settings
                        PreferenceCategoryHeader(title = "Notifications")

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Daily Habit Reminders

                                SwitchPreferenceItemInCard(
                                    title = "Daily Habit Reminders",
                                    description = "Get reminders for your daily habits",
                                    isChecked = currentHabitReminderState,
                                    onValueChange = {
                                        viewModel.saveHabitReminderState(!currentHabitReminderState)
                                    }
                                )

                                CHorizontalDivider()



                                // Goal Tracking Reminders
                                SwitchPreferenceItemInCard(
                                    title = "Goal Tracking Reminders",
                                    description = "Get reminders for your goal progress",
                                    isChecked = currentGoalReminderState,
                                    onValueChange = {
                                        viewModel.saveGoalReminderState(!currentGoalReminderState)
                                    }
                                )

                                CHorizontalDivider()



                                // Weekly Schedule Notifications
                                SwitchPreferenceItemInCard(
                                    title = "Weekly Schedule Notifications",
                                    description = "Get reminders for weekly planning",
                                    isChecked = currentScheduleReminderState,
                                    onValueChange = {
                                        viewModel.saveScheduleReminderState(!currentScheduleReminderState)
                                    }
                                )
                            }
                        }

                        PreferenceCategoryHeader(title = "Support")

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Contact / Feedback
                                PreferenceItemInCard(
                                    title = "Contact / Feedback",
                                    description = "Send feedback or get help",
                                    onClick = {
                                        showContactORFeedbackOverlay = true
                                    }
                                )

                                CHorizontalDivider()


                                // FAQ / Help
                                PreferenceItemInCard(
                                    title = "FAQ / Help",
                                    description = "Common issues & how to use features",
                                    onClick = {
                                        showFAQOverlay = true
                                    }
                                )

                                CHorizontalDivider()


                                // App Version
                                PreferenceItemInCard(
                                    title = "App Version",
                                    description = "1.0.0",
                                    isClickable = false,
                                )
                            }
                        }

                    Text(
                        text = "© 2024 TrackWise. All rights reserved.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp)
                    )

                    // Add some space at the bottom
                        Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }


    if(showAppThemeOverlay) {
        AppThemeOverlay(
            viewModel = viewModel,
            onDismiss = {
                showAppThemeOverlay = false
            })
    }

    if(showStartOfTheWeekOverlay){
        StartOfTheWeekOverlay(viewModel = viewModel,
            onDismiss = {showStartOfTheWeekOverlay = false})
    }

    if(showDefaultTimeFormatOverlay){
        DefaultTimeFormatOverlay(viewModel = viewModel,
            onDismiss = {showDefaultTimeFormatOverlay = false})
    }

    if(showContactORFeedbackOverlay){
        ContactOrFeedbackOverlay(
            onDismiss = {showContactORFeedbackOverlay = false})
    }

    if(showFAQOverlay){
        FAQOverlay(
            onDismiss = {showFAQOverlay = false})
    }

}



@Composable
fun PreferenceCategoryHeader(title: String) {
    Column(modifier = Modifier.padding(top = 16.dp, bottom = 2.dp, start = 16.dp)) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onPrimary.copy(0.6f),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun PreferenceItemInCard(
    title: String,
    description: String,
    isClickable: Boolean = true,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isClickable) { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)

            )
        }

        if (isClickable) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = MaterialTheme.colorScheme.onPrimary.copy(0.2f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun SwitchPreferenceItemInCard(
    title: String,
    description: String,
    isChecked: Boolean,
    onValueChange: (Boolean) -> Unit
) {
    var checked by remember { mutableStateOf(isChecked) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)

            )
        }

        CustomToggleButton(
            modifier = Modifier.padding(start = 10.dp),
            checked = checked,
            onCheckedChange = {
                checked = it
                onValueChange(it)
            },
            width = 48.dp,
            height = 28.dp,
            thumbSize = 20.dp
        )
    }
}

@Composable
fun CHorizontalDivider(modifier: Modifier = Modifier){
    HorizontalDivider(modifier = modifier.padding(start = 16.dp), color = MaterialTheme.colorScheme.onPrimary.copy(0.1f))
}



