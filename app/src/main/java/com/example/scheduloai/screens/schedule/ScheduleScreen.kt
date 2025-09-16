package com.example.scheduloai.screens.schedule

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.scheduloai.components.BottomNavigationBar
import com.example.scheduloai.components.TopAppBar
import com.example.scheduloai.model.reminder.ReminderType
import com.example.scheduloai.model.scheduleModel.DayInfo
import com.example.scheduloai.data.entity.WeeklyTask
import com.example.scheduloai.reminderWorkSpace.ReminderViewModel
import com.example.scheduloai.utils.UserPreferences
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun ScheduleScreen(navController: NavController,
                   weeklyScheduleViewModel: WeeklyScheduleViewModel = hiltViewModel(),
                   reminderViewModel: ReminderViewModel = hiltViewModel()

) {

    var showAddGoalTemplate by rememberSaveable { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                screenLabel = "Weekly Schedule",
                isActionIcon = true
            ) {
                showAddGoalTemplate = true
            }
        },
        bottomBar = { BottomNavigationBar(navController) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDeleteDialog = true },
                modifier = Modifier,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {

                Icon(imageVector = Icons.Filled.RestartAlt, contentDescription = "Restart week")
            }
        },
        containerColor = Color.Transparent
    ) {
        Surface(
            modifier = Modifier
                .padding(paddingValues = it)
                .fillMaxSize(),
            color = Color.Transparent
        ) {
            ScheduleScreenMainContent(
                weeklyScheduleViewModel = weeklyScheduleViewModel,
                reminderViewModel = reminderViewModel
            )
        }
    }

    if (showAddGoalTemplate) {
        AddTaskOverlay(
            viewmodel = weeklyScheduleViewModel,
            onDismiss = { showAddGoalTemplate = false },
            onAddTask = { task ->
                weeklyScheduleViewModel.addTask(task)
            },
            onReminderAdd = {reminder ->
                reminderViewModel.addReminder(reminder)
            }
        )
    }

    if(showDeleteDialog){
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text( text = "Reset Week", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Medium)
            },
            text = { Text(text =
                        "This will permanently delete all your scheduled tasks for the current week.\n" +
                        "You'll start with a clean planner to re-add new tasks.",
                color = MaterialTheme.colorScheme.onPrimary.copy(0.6f),

                ) },
            confirmButton = {
                TextButton(onClick = {

                    // remove tasks from Task table
                    weeklyScheduleViewModel.resetWeeklySchedule()

                    // remove tasks' reminders from reminder table
                    reminderViewModel.deleteReminderByType(type = ReminderType.TASK)

                    reminderViewModel.rescheduleAllReminders()

                    showDeleteDialog = false

                }) {
                    Text( text = "Delete",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                }) {
                    Text( text = "Cancel",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            },
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    }


}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun ScheduleScreenMainContent(
    weeklyScheduleViewModel: WeeklyScheduleViewModel,
    reminderViewModel: ReminderViewModel
) {


    val selectedDayIndex by weeklyScheduleViewModel.selectedDayIndex.collectAsState() // Default to Monday
    val listOfTaskByDate by weeklyScheduleViewModel.dailyTasks.collectAsState()

    val defaultTimeFormat = UserPreferences.getTimeFormatOnce(LocalContext.current)
    val is24Hour = defaultTimeFormat == "24 Hour"

    val currentDate = LocalDate.now()
    val weekDays = remember { getWeekDays(currentDate) }
    val timeSlots = remember { getTimeSlots(is24Hour) }

    // State for selected day

    // Sample tasks with multiple hours slots - replace with your actual data

    val scrollState = rememberScrollState()

    LaunchedEffect(selectedDayIndex) {
        scrollState.animateScrollTo(0)
    }
    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // Days header row
        WeekDaysHeader(
            weekDays = weekDays,
            selectedDayIndex = selectedDayIndex,
            onDayClick = { dayIndex ->
                weeklyScheduleViewModel.onDayIndexSelected(dayIndex)
            }
        )
        // Schedule grid for selected day only
        ScheduleGrid(
            timeSlots = timeSlots,
            scrollState = scrollState,
    //           tasks = sampleTasks.filter { it.dayIndex == selectedDayIndex }
            tasks = listOfTaskByDate,
            weeklyScheduleViewModel = weeklyScheduleViewModel,
            reminderViewModel = reminderViewModel
        )
    }
}

@Composable
fun WeekDaysHeader(
    weekDays: List<DayInfo>,
    selectedDayIndex: Int,
    onDayClick: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            weekDays.forEachIndexed { index, day ->
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    DayCard(
                        dayInfo = day,
                        isSelected = selectedDayIndex == index,
                        onClick = { onDayClick(index) }
                    )
                }
            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun ScheduleGrid(timeSlots: List<String>,
                 weeklyScheduleViewModel: WeeklyScheduleViewModel,
                 reminderViewModel: ReminderViewModel,
                 scrollState: ScrollState,
                 tasks: List<WeeklyTask>) {

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 10.dp, start = 10.dp, end = 15.dp)
            .verticalScroll(scrollState)
    ) {

            // Time column
        TimeColumn(timeSlots = timeSlots)

        // Single day column showing tasks for selected day
        SingleDayColumn(tasks = tasks,
            weeklyScheduleViewModel = weeklyScheduleViewModel,
            reminderViewModel = reminderViewModel)
    }

}


@Composable
fun TimeColumn(timeSlots: List<String>) {
    Column(
        modifier = Modifier
            .width(60.dp)
    ) {
        timeSlots.forEach { timeSlot ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(4.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = timeSlot,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(0.6f),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun SingleDayColumn(tasks: List<WeeklyTask>,
                    weeklyScheduleViewModel: WeeklyScheduleViewModel,
                    reminderViewModel: ReminderViewModel
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {

        // Task cards for the selected day
        tasks.forEach { task ->
            TaskCard(
                weeklyScheduleViewModel = weeklyScheduleViewModel,
                reminderViewModel = reminderViewModel,
                task = task)
        }
    }
}






