package com.example.scheduloai.screens.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.net.toUri


@Composable
fun AppearanceCard(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimary
        )

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Done,
                contentDescription = "selected Theme",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}


@Composable
fun AppThemeOverlay(
    viewModel: SettingScreenViewModel = hiltViewModel(),
    onDismiss: () -> Unit,
){

    val list = listOf<String>("Automatic", "Dark", "Light")

    val currentTheme by viewModel.theme.collectAsStateWithLifecycle()

    _root_ide_package_.com.example.scheduloai.components.HorizontalDrawer(
        onDismiss = { onDismiss() }
    ) { dismiss ->

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp)
                    .background(color = Color.Transparent)
                    .padding(vertical = 10.dp, horizontal = 20.dp)
            ) {
                // Close button (left aligned)
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clickable(onClick = { dismiss() }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Close",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onPrimary

                    )

                }

                // Title (center aligned)
                Text(
                    text = "Appearance",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Surface(
                modifier = Modifier.padding(top = 30.dp, start = 16.dp, end = 16.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,


                ) {
                LazyColumn {
                    itemsIndexed(items = list) { index, value ->
                        AppearanceCard(
                            title = value,
                            isSelected = value == currentTheme,
                        ) {
                            viewModel.setTheme(value)
                            dismiss()
                        }
                        if (index < list.size - 1) {
                            CHorizontalDivider(modifier = Modifier.padding(start = 0.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StartOfTheWeekOverlay(
    viewModel: SettingScreenViewModel,
    onDismiss: () -> Unit
) {
    val listOfDays = listOf<String>("Sunday", "Monday", "Tuesday", "Wednesday", "ThursDay", "Friday", "Saturday")

    val currentStartOfTheWeek = viewModel.startOfTheWeek.collectAsStateWithLifecycle().value

    _root_ide_package_.com.example.scheduloai.components.HorizontalDrawer(onDismiss = { onDismiss.invoke() }) { dismiss ->

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp)
                    .background(color = Color.Transparent)
                    .padding(vertical = 10.dp, horizontal = 20.dp)
            ) {
                // Close button (left aligned)
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clickable(onClick = { dismiss() }),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Close",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onPrimary

                    )
                }

                // Title (center aligned)
                Text(
                    text = "Start of the Week",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Surface(
                modifier = Modifier.padding(top = 30.dp, start = 16.dp, end = 16.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,

                ) {
                LazyColumn {
                    itemsIndexed(items = listOfDays) { index, value ->
                        AppearanceCard(
                            title = value,
                            isSelected = value == currentStartOfTheWeek,
                        ) {
                            viewModel.saveStartOfTheWeek(value)
                            dismiss()
                        }
                        if (index < listOfDays.size - 1) {
                            CHorizontalDivider(modifier = Modifier.padding(start = 0.dp))
                        }
                    }
                }
            }
        }
    }

}

@Composable
fun DefaultTimeFormatOverlay(
    viewModel: SettingScreenViewModel,
    onDismiss: () -> Unit

) {
    val listOfDays = listOf<String>("24 Hour", "12 Hour")

    val currentTimeFormat = viewModel.defaultTimeFormat.collectAsStateWithLifecycle().value


    _root_ide_package_.com.example.scheduloai.components.HorizontalDrawer(onDismiss = { onDismiss.invoke() }) { dismiss ->

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 3.dp)
                    .background(color = Color.Transparent)
                    .padding(vertical = 10.dp, horizontal = 20.dp)
            ) {
                // Close button (left aligned)
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clickable(onClick = { dismiss() }),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Close",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onPrimary

                    )
                }

                // Title (center aligned)
                Text(
                    text = "Start of the Week",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Surface(
                modifier = Modifier.padding(top = 30.dp, start = 16.dp, end = 16.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                LazyColumn {
                    itemsIndexed(items = listOfDays) { index, value ->
                        AppearanceCard(
                            title = value,
                            isSelected = currentTimeFormat == value,
                        ) {
                            viewModel.saveDefaultTimeFormat(value)
                            dismiss()
                        }
                        if (index < listOfDays.size - 1) {
                            CHorizontalDivider(modifier = Modifier.padding(start = 0.dp))
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun ContactOrFeedbackOverlay(
    onDismiss: () -> Unit

) {
    _root_ide_package_.com.example.scheduloai.components.HorizontalDrawer(onDismiss = { onDismiss.invoke() }) { dismiss ->


        val listState = rememberScrollState()

        val isScrolled = remember {
            derivedStateOf {
                listState.value > 0
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = if (isScrolled.value) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                .padding(vertical = 10.dp, horizontal = 20.dp)
        ) {
            // Close button (left aligned)
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable(onClick = { dismiss() }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBackIosNew,
                    contentDescription = "Close",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onPrimary

                )
            }


            // Title (center aligned)
            Text(
                text = "Frequently Asked Questions",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Horizontal line
        if (isScrolled.value) {
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp),
                color = MaterialTheme.colorScheme.onPrimary.copy(0.1f)
            )
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            val context = LocalContext.current
            var feedbackText by remember { mutableStateOf("") }
            var bugReportText by remember { mutableStateOf("") }
            var showFeedbackDialog by remember { mutableStateOf(false) }
            var showBugReportDialog by remember { mutableStateOf(false) }
            var showSuccessMessage by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(listState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Header Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ContactSupport,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "We'd love to hear from you!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "If you have questions, suggestions, or issues, please reach out. Your feedback helps us improve TrackWise!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Contact Options Section
                Text(
                    text = "Contact Options",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                // In-App Feedback Card
                ContactOptionCard(
                    icon = Icons.Default.Feedback,
                    title = "Send Feedback",
                    description = "Share your thoughts and suggestions",
                    buttonText = "Write Feedback",
                    onClick = { showFeedbackDialog = true }
                )

                // Bug Report Card
                ContactOptionCard(
                    icon = Icons.Default.BugReport,
                    title = "Report a Bug",
                    description = "Help us fix issues you've encountered",
                    buttonText = "Report Bug",
                    onClick = { showBugReportDialog = true }
                )


                // Rating Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Row(
                            modifier = Modifier,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )

                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )

                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )

                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )

                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )

                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Enjoying TrackWise?",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Your rating helps others discover our app!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { openPlayStore(context) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Rate on Play Store",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Feedback Dialog
            if (showFeedbackDialog) {
                AlertDialog(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    onDismissRequest = { showFeedbackDialog = false },
                    title = {
                        Text(
                            text = "Share Your Feedback",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    text = {
                        Column {
                            Text(
                                text = "Tell us what you think about TrackWise:",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = feedbackText,
                                onValueChange = { feedbackText = it },
                                placeholder = {
                                    Text(
                                        text = "Your feedback...",
                                        color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                maxLines = 5
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                // Here you would typically send the feedback to your backend
                                submitFeedback(context, feedbackText)
                                showFeedbackDialog = false
                                feedbackText = ""
                                showSuccessMessage = true
                            },
                            enabled = feedbackText.isNotBlank(),
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)
                        ) {
                            Text("Send Feedback")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showFeedbackDialog = false },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Bug Report Dialog
            if (showBugReportDialog) {
                AlertDialog(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    onDismissRequest = { showBugReportDialog = false },
                    title = {
                        Text(
                            text = "Report a Bug",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    text = {
                        Column {
                            Text(
                                text = "Device Info:\n• Android ${Build.VERSION.RELEASE}\n• Model: ${Build.MODEL}\n• App Version: 1.0.0\n\nDescribe the issue:",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = bugReportText,
                                onValueChange = { bugReportText = it },
                                placeholder = {
                                    Text(
                                        text = "What happened? Steps to reproduce...",
                                        color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                maxLines = 5
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                // Submit bug report
                                submitBugReport(context, bugReportText)
                                showBugReportDialog = false
                                bugReportText = ""
                                showSuccessMessage = true
                            },
                            enabled = bugReportText.isNotBlank(),
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)
                        ) {
                            Text("Submit Report")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showBugReportDialog = false },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)
                        ) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Success Message
            if (showSuccessMessage) {
                LaunchedEffect(showSuccessMessage) {
                    delay(3000)
                    showSuccessMessage = false
                }
            }
        }
    }

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FAQOverlay(
    onDismiss: () -> Unit

) {
    _root_ide_package_.com.example.scheduloai.components.HorizontalDrawer(onDismiss = { onDismiss() }) { dismiss ->

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            val faqCategories = listOf(
                FAQCategory(
                    title = "General Usage",
                    items = listOf(
                        FAQItem(
                            question = "How do I create a new habit?",
                            answer = "Tap the “+” button on the habit screen and select Habit. Enter the habit name, choose its frequency (daily, weekly, or custom), and set a start date. You can optionally add an end date if you don’t plan to continue the habit permanently. You may also set a reminder time to receive notifications and pick a color theme to personalize the habit. Once you’re done, tap Save."
                        ),
                        FAQItem(
                            question = "How do I create a new goal?",
                            answer = "Tap the “+” button on the goal screen and select Goal. Enter a title and description, choose a priority level (Low, Medium, or High), and set a deadline for completing the goal. You can also break the goal into multiple steps, which help track your progress toward completion. Once everything is set, tap Save."
                        ),
                        FAQItem(
                            question = "How can I schedule my week?",
                            answer = "You can schedule the week by simply adding tasks on the Weekly Schedule screen. Tap the “+” button to create a new task, give it a title (and an optional description), then set the start time and end time. Choose the recurrence (all days of the week or specific days), and set a reminder time for how early you’d like to be notified before the task begins. Once done, tap Save"
                        ),
                        FAQItem(
                            question = "What's the difference between a habit, a goal, and a schedule?",
                            answer = "Habits are recurring activities you want to build (like 'drink 8 glasses of water daily'). Goals have specific targets and deadlines (like 'read 12 books this year'). Schedules are time-based activities with specific start and end times."
                        ),
                        FAQItem(
                            question = "Can I delete a habit, goal and task?",
                            answer = "Yes! Long-press on any habit or goal or task to see delete options. Deleting will permanently remove all associated data."
                        ),
                        FAQItem(
                            question = "Can I edit a habit, goal, or schedule after creating it?",
                            answer = "Yes! Tap on any habit, goal, or task to open its details. On the top-right corner, you’ll find the edit icon. Tap it to navigate to the update screen, where you can modify habits and goals. For tasks, you can only update the name and description. If you want to change anything else about a task, you’ll need to delete it and create a new one."
                        ),
                        FAQItem(
                            question = "How do reminders work?",
                            answer = "You can set reminders for habits and tasks, and the app will notify you at the exact time you choose. For goals, reminders are sent at a random time during the day to help keep you motivated. You can customize a habit’s reminder by updating the habit settings, but for goals and tasks, reminder settings cannot be customized."
                        ),
                        FAQItem(
                            question = "Why don’t I get reminders?",
                            answer = "First, make sure you have granted \"notification permission\" to Track Wise. Then, check if the app has \"Alarms & Reminders permission\", because the app schedules reminders at specific times. To enable it, go to \"Settings → Apps → Menu → Special Access → Alarms & Reminders\" and turn it on for Track wise. Once granted, reminders will notify you at the scheduled time."
                        )
                    )
                ),
                FAQCategory(
                    title = "Customization",
                    items = listOf(
                        FAQItem(
                            question = "Can I change the theme (light/dark)?",
                            answer = "Yes! Go to Settings → App Theme, then choose between Light, Dark, or Automatic. If you select Automatic, the app will adapt based on your device’s system theme."
                        ),
                        FAQItem(
                            question = "Can I disable reminders for a habit, task, or goal?",
                            answer = "Yes! Go to Settings, then under the 'Notifications' section you will find the option to disable reminders."
                        ),
                        FAQItem(
                            question = "Can I reorder my tasks, goals, or habits?",
                            answer = "No, reordering is not supported at the moment."
                        )
                    )
                ),
                FAQCategory(
                    title = "Progress & Data",
                    items = listOf(
                        FAQItem(
                            question = "How does progress tracking work?",
                            answer = "You can view the history of your habits for the past 3 months. For goals, each goal’s steps are displayed in the details so you can track progress toward completion."
                        ),
                        FAQItem(
                            question = "How can I reset my Weekly Schedule?",
                            answer = "Go to the Weekly Schedule screen and tap the \"Reset\" button at the bottom-right corner. This will delete all tasks currently in your schedule, allowing you to add new ones. If you have \"Auto Reset Weekly Tasks\" enabled in Settings, the weekly schedule will update automatically at the start of the week. You can disable this option if you prefer to reset it manually whenever you want."
                        ),
                        FAQItem(
                            question = "Does the app save my data if I uninstall?",
                            answer = "Your data is stored locally on your device. If you uninstall the app, all data will be lost."
                        )
                    )
                ),
                FAQCategory(
                    title = "Account & Data",
                    items = listOf(
                        FAQItem(
                            question = "Do I need to create an account?",
                            answer = "No account required! TrackWise works completely offline. Your data stays private on your device - we don't collect or store any personal information on external servers."
                        ),
                        FAQItem(
                            question = "Will my data be private?",
                            answer = "Absolutely. All your habits, goals, and progress data remain on your device. TrackWise doesn't transmit any personal data to external servers or third parties."
                        ),
                        FAQItem(
                            question = "Is there a way to back up my data?",
                            answer = "No, backing up data is not supported at the moment, but we plan to add this feature in a future update."
                        )
                    )
                ),
                FAQCategory(
                    title = "Support",
                    items = listOf(
                        FAQItem(
                            question = "What should I do if I find a bug?",
                            answer = "We appreciate bug reports! Go to Settings → 'Contact & Feedback' → 'Report a Bug'. Include details about what happened and your device model to help us fix it quickly."
                        ),
                        FAQItem(
                            question = "How do I suggest a new feature?",
                            answer = "Love to hear your ideas! Use Settings → 'Contact & Feedback' → 'Send Feedback'. Describe your suggestion and how it would help you - we read every submission!"
                        )
                    )
                )
            )

            val listState = rememberScrollState()

            val isScrolled = remember {
                derivedStateOf {
                    listState.value > 0
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = if (isScrolled.value) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                    .padding(vertical = 10.dp, horizontal = 20.dp)
            ) {
                // Close button (left aligned)
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .clickable(onClick = { dismiss() }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Close",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.onPrimary

                    )
                }


                // Title (center aligned)
                Text(
                    text = "Frequently Asked Questions",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // Horizontal line
            if (isScrolled.value) {
                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(0.1f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 16.dp)
                    .verticalScroll(listState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Spacer(modifier = Modifier.height(1.dp))

                Card(
                    modifier = Modifier
                        .border(
                            1.dp, MaterialTheme.colorScheme.onPrimary.copy(0.1f),
                            RoundedCornerShape(8.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Text(
                        text = "Here are some common questions and answers to help you get the most out of TrackWise.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                }

                faqCategories.forEach { category ->
                    FAQCategoryCard(category = category)
                }

                Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))

            }

        }
    }
}


fun openPlayStore(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, "market://details?id=${context.packageName}".toUri())
    context.startActivity(intent)
}

fun submitFeedback(context: Context, feedback: String) {
    // For now, we'll open email as fallback
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:".toUri()
        putExtra(Intent.EXTRA_EMAIL, arrayOf("feedback@trackwise.com"))
        putExtra(Intent.EXTRA_SUBJECT, "TrackWise Feedback")
        putExtra(Intent.EXTRA_TEXT, feedback)
    }
    context.startActivity(Intent.createChooser(intent, "Send Feedback"))
}

fun submitBugReport(context: Context, bugReport: String) {
    val deviceInfo = "Device Info:\n• Android ${Build.VERSION.RELEASE}\n• Model: ${Build.MODEL}\n• App Version: 1.0.0\n\nBug Report:\n$bugReport"

    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:".toUri()
        putExtra(Intent.EXTRA_EMAIL, arrayOf("bugs@trackwise.com"))
        putExtra(Intent.EXTRA_SUBJECT, "TrackWise Bug Report")
        putExtra(Intent.EXTRA_TEXT, deviceInfo)
    }
    context.startActivity(Intent.createChooser(intent, "Send Bug Report"))
}

@Composable
fun ContactOptionCard(
    icon: ImageVector,
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White)
            ) {
                Text(text = buttonText, fontWeight = FontWeight.Bold)
            }
        }
    }
}
// FAQ starts

@Composable
fun FAQCategoryCard(category: FAQCategory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Category Title
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // FAQ Items
            category.items.forEachIndexed { index, faqItem ->
                FAQItemCard(
                    faqItem = faqItem,
                    isLast = index == category.items.size - 1
                )
            }
        }
    }
}

@Composable
fun FAQItemCard(
    faqItem: FAQItem,
    isLast: Boolean = false,
) {
    var isExpanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(300),
        label = "rotation"
    )

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Question (clickable)
        val interactionSource = remember { MutableInteractionSource() }
        Surface(
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null // removes ripple/hover
                    ) {
                        isExpanded = !isExpanded
                    }
            ) {


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = faqItem.question,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .rotate(rotationAngle),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Answer (expandable)
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(animationSpec = tween(300)),
            exit = shrinkVertically(animationSpec = tween(300))
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = faqItem.answer,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }
        }

        // Divider (except for last item)
        if (!isLast) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f)
            )
        }
    }
}

data class FAQItem(
    val question: String,
    val answer: String,
)

data class FAQCategory(
    val title: String,
    val items: List<FAQItem>,
)




