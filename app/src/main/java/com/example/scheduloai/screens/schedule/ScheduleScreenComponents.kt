package com.example.scheduloai.screens.schedule

import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType
import com.example.scheduloai.model.scheduleModel.RecurrenceType
import com.example.scheduloai.model.scheduleModel.DayInfo
import com.example.scheduloai.data.entity.WeeklyTask
import com.example.scheduloai.reminderWorkSpace.ReminderViewModel
import com.example.scheduloai.utils.UserPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

fun getWeekDays(startDate: LocalDate): List<DayInfo> {
    val dayOfWeek = startDate.dayOfWeek
    val daysFromSunday = (dayOfWeek.value % 7) // Sunday = 0, Monday = 1, ..., Saturday = 6
    val sunday = startDate.minusDays(daysFromSunday.toLong())
    val dayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())

    return (0..6).map { dayOffset ->
        val date = sunday.plusDays(dayOffset.toLong())
        DayInfo(
            dayName = date.format(dayFormatter),
            date = date
        )
    }
}


fun getTimeSlots(is24hours: Boolean): List<String> {
    val hours = (0..23).map { hour ->
        if (is24hours) {
            String.format(Locale.getDefault(), "%02d:00", hour)
        } else {
            when (hour) {
                0 -> "12 AM"
                in 1..11 -> "$hour AM"
                12 -> "12 PM"
                else -> "${hour - 12} PM"
            }
        }
    }

    // Add 12 AM at the end to represent the next day's start
    val endSlot = if (is24hours) {
        "00:00"
    } else {
        "12 AM"
    }

    return hours + endSlot
}



@Composable
fun DayCard(
    dayInfo: DayInfo,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isToday = dayInfo.date == LocalDate.now()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> MaterialTheme.colorScheme.primary
                isToday -> MaterialTheme.colorScheme.onTertiaryContainer
                else -> Color.Transparent
            }
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayInfo.dayName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    else -> MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                }
            )
            Text(
                text = dayInfo.date.dayOfMonth.toString(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    else -> MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                }
            )
        }
    }
}


@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun TaskCard(
    weeklyScheduleViewModel: WeeklyScheduleViewModel,
    reminderViewModel: ReminderViewModel,
    task: WeeklyTask
) {

    val baseHour = 0
    val hourHeight = 60.dp
    val spacerHeight = 4.dp
    val blockHeight = hourHeight + spacerHeight

    val startHour = task.startTime
    val rawEndHour = task.endTime

// treat end <= start as next day
    val endHour = if (rawEndHour <= startHour) rawEndHour + 24 else rawEndHour

    val numberOfHours = (endHour - startHour).coerceAtLeast(1)

    val topOffset = (((task.startTime - baseHour) + 0.5f) * blockHeight.value).dp
    val height = (numberOfHours * blockHeight.value - spacerHeight.value).dp

    // Calculate bubble size based on card height
    val bubbleSize = (height * 0.9f).coerceAtMost(200.dp)

    // State for showing custom action menu and delete dialog
    var showActionMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Animation for scaling the card and menu
    val cardScale by animateFloatAsState(
        targetValue = if (showActionMenu) 0.90f else if(task.isCompleted) 0.95f else 1f,
        animationSpec = tween(durationMillis = 200)
    )

    val menuScale by animateFloatAsState(
        targetValue = if (showActionMenu) 1f else 0f,
        animationSpec = tween(durationMillis = 200)
    )

    var showTaskDetails by remember {mutableStateOf(false)}

    var reminder by remember {  mutableStateOf<Reminder>(Reminder(id = 0, type = ReminderType.HABIT, title = "")) }

    LaunchedEffect(task.id) {
        reminder = reminderViewModel.getReminderByIdAndType(
            id = task.id,
            type = ReminderType.TASK
        )
    }


    if(showTaskDetails){
        TaskDetailsOverlay(task, viewModel = weeklyScheduleViewModel){
            showTaskDetails = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .offset(y = topOffset)
            .scale(cardScale)
            .padding(2.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        showActionMenu = true
                    },
                    onTap = {
                        showTaskDetails = true
                    }
                )
            },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {


        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top left corner bubble - cropped circle
            Box(
                modifier = Modifier
                    .size(bubbleSize)
                    .offset(
                        x = -(bubbleSize * 0.3f),
                        y = -(bubbleSize * 0.4f)
                    )
                    .background(
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.05f),
                        shape = CircleShape
                    )
                    .align(Alignment.TopStart)
            )

            // Bottom center bubble - half circle
            Box(
                modifier = Modifier
                    .size(bubbleSize * 0.8f)
                    .offset(
                        x = bubbleSize * 0.35f,
                        y = bubbleSize * 0.5f
                    )
                    .background(
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.05f),
                        shape = CircleShape
                    )
                    .align(Alignment.BottomCenter)
            )

            // Animated completion background
//            AnimatedCompletionBackground(
//                isCompleted = task.isCompleted,
//                modifier = Modifier.matchParentSize(),
////                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f)
//            )
            GlassyCompletionBackground(
                isCompleted = task.isCompleted,
                modifier = Modifier.matchParentSize(),
            )


            // Content layer
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Task content - takes available space minus button space
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp, start = 16.dp), // Add padding to create space from button
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = task.title,
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!task.description.isNullOrEmpty()) {
                        Text(
                            text = task.description.toString(),
                            color = MaterialTheme.colorScheme.onPrimary.copy(0.8f),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // Modern completion toggle - Fixed width
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                        )
                        .clickable {
                            // on complete task
                            weeklyScheduleViewModel.toggleGoalCompletion(task)
                        }
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Mark as incomplete",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        // Empty circle for uncompleted tasks
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Mark as complete",
                            tint = MaterialTheme.colorScheme.background,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    // Custom action menu that appears below the task
    if (showActionMenu) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .offset(y = topOffset)
                .zIndex(10f)
        ) {
            // Semi-transparent overlay to detect clicks outside
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) {
                        showActionMenu = false
                    }
            )

            // Custom action card positioned below the task
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 8.dp)
                    .scale(menuScale)
                    .wrapContentSize(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clickable {
                            showDeleteDialog = true
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFB3261E),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Delete",
                        color = Color(0xFFB3261E),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog) {
        AlertDialog(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            onDismissRequest = {
                showActionMenu = false
                showDeleteDialog = false },
            title = {
                Text(
                    text = "Delete Task",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Medium
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${task.title}\"?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        weeklyScheduleViewModel.deleteTask(task)
                        reminderViewModel.deleteReminder(reminder)

                        showActionMenu = false
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showActionMenu = false
                        showDeleteDialog = false }
                ) {
                    Text(text = "Cancel",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskOverlay(
    viewmodel: WeeklyScheduleViewModel,
    onDismiss: () -> Unit,
    onAddTask: (WeeklyTask) -> Unit,
    onReminderAdd: (Reminder) -> Unit
) {

    val coroutineScope = rememberCoroutineScope()

    var visibleInternal by remember { mutableStateOf(false) }
    var triggerDismiss by remember { mutableStateOf(false) }

    val currentDate = LocalDate.now()
    val weekDays = remember { getWeekDays(currentDate) }

    val defaultTimeFormat = UserPreferences.getTimeFormatOnce(LocalContext.current)
    val is24Hour = defaultTimeFormat == "24 Hour"

    // Form state
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedStartTime by remember { mutableStateOf(LocalTime.of(9, 0)) }
    var selectedEndTime by remember { mutableStateOf(LocalTime.of(10, 0)) }
    var recurrenceType by remember { mutableStateOf(RecurrenceType.SPECIFIC_DAYS) }
    var selectedDays by remember { mutableStateOf(setOf<String>()) }
    var selectedDaysIndex by remember { mutableStateOf(setOf<Int>()) }
    var reminderMinutes by remember { mutableIntStateOf(15) }

    // UI state
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    var showReminderDropdown by remember { mutableStateOf(false) }

    // context for toast msg
    val context = LocalContext.current

    // ✅ Start animation when composable is added
    LaunchedEffect(Unit) {
        visibleInternal = true
    }

    // ✅ Animate and delay before removing from composition
    LaunchedEffect(triggerDismiss) {
        if (triggerDismiss) {
            delay(300)
            onDismiss()
            triggerDismiss = false
        }
    }


    val cardOffset by animateDpAsState(
        targetValue = if (visibleInternal) 0.dp else 1000.dp,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "card_slide"
    )

    val overlayAlpha by animateFloatAsState(
        targetValue = if (visibleInternal) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "overlay_alpha"
    )

    fun animateDismiss() {
        visibleInternal = false
        triggerDismiss = true
    }

    fun getDayName(index: Int): String {
        return when (index) {
            0 -> "Sunday"
            1 -> "Monday"
            2 -> "Tuesday"
            3 -> "Wednesday"
            4 -> "Thursday"
            5 -> "Friday"
            6 -> "Saturday"
            else -> "Unknown Day"
        }
    }


    fun handleAddTask() {
        coroutineScope.launch {
            if (title.isNotBlank()){

                if(
                    recurrenceType == RecurrenceType.WEEKLY ||
                    (recurrenceType == RecurrenceType.SPECIFIC_DAYS && selectedDays.isNotEmpty())
                ){
                    val formatter = DateTimeFormatter.ofPattern("HH:mm")
                    val indices = when (recurrenceType) {
                        RecurrenceType.WEEKLY -> (0..6).toList()
                        RecurrenceType.SPECIFIC_DAYS -> selectedDaysIndex
                    }

                    for (index in indices) {
                        val isOverlapping = viewmodel.taskOverlaps(
                            index,
                            selectedStartTime.hour,
                            selectedEndTime.hour
                        )

                        if (isOverlapping) {
                            Toast.makeText(context, "Task already scheduled on ${getDayName(index)} " +
                                    "from ${selectedStartTime.format(formatter)} " +
                                    "to ${selectedEndTime.format(formatter)}", Toast.LENGTH_LONG).show()
                            continue
                        }

                        val id = UUID.randomUUID().hashCode()

                        val task = WeeklyTask(
                            id = id,
                            title = title,
                            description = description.takeIf { it.isNotBlank() },
                            dayIndex = index,
                            startTime = selectedStartTime.hour,
                            endTime = selectedEndTime.hour,
                            remindBefore = reminderMinutes,
                            isCompleted = false,
                            createdAt = LocalDate.now().toString()
                        )
                        onAddTask(task)

                        // Only add reminder if task is added
                        val reminder = Reminder(
                            id = id,
                            type = ReminderType.TASK,
                            title = title,
                            triggerTime = selectedStartTime.format(formatter),
                            notifyBefore = reminderMinutes,
                            date = weekDays[index].date.toString()
                        )
                        onReminderAdd(reminder)
                    }

                    animateDismiss()
                }
                else if (recurrenceType == RecurrenceType.SPECIFIC_DAYS && selectedDays.isEmpty()){
                    Toast.makeText(context, "No days selected. Choose a day to schedule your task.", Toast.LENGTH_LONG).show()
                }
            }
            else if(title.isBlank()){
                Toast.makeText(context, "Oops! Looks like you forgot the title.", Toast.LENGTH_SHORT).show()
            }
        }
    }



    BackHandler {
        animateDismiss() // This will close the overlay instead of exiting the app
    }

    if (visibleInternal || triggerDismiss) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = overlayAlpha * 0.2f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = visibleInternal && !triggerDismiss
                ) { animateDismiss() }
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.95f)
                    .align(Alignment.BottomCenter)
                    .offset(y = cardOffset)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { /* Prevent dismiss when clicking on card */ },
                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
                colors = CardDefaults.cardColors(
                    MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 24.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {

                    val listState = rememberLazyListState()

                    val isScrolled = remember {
                        derivedStateOf {
                            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
                        }
                    }


                    // Header
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(color = if (isScrolled.value) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                .padding(vertical = 10.dp, horizontal = 20.dp),
                        ) {
                            // Close button (left aligned)
                            IconButton(
                                onClick = { animateDismiss() },
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = MaterialTheme.colorScheme.onPrimary,

                                )
                            }

                            // Title (center aligned)
                            Text(
                                text = "Add Task",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.Center),
                                color = MaterialTheme.colorScheme.onPrimary
                            )

                            // Save button
                            Card(modifier = Modifier
                                .clickable {
                                    handleAddTask()
                                }
                                .align(Alignment.CenterEnd)
                                .clip(RoundedCornerShape(5.dp)),
                                colors = CardDefaults.cardColors(
                                    containerColor = if(title.isNotBlank()) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(0.5f),
                                ),
                                shape = RoundedCornerShape(5.dp)

                            ) {
                                Text(
                                    text = "Save",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    color = if(title.isNotBlank())MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                                )
                            }
                        }
                    }

                    // Horizontal line
                    if (isScrolled.value) {
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f)
                        )
                    }


                    // Scrollable content
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {


                        // Title Field - Modern style
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Task Title",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    elevation = CardDefaults.cardElevation(0.dp)
                                ) {
                                    BasicTextField(
                                        value = title,
                                        onValueChange = { title = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences,
                                            imeAction = ImeAction.Done
                                        ),
                                        decorationBox = { innerTextField ->
                                            if (title.isEmpty()) {
                                                Text(
                                                    text = "Enter task title...",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                                )
                                            }
                                            innerTextField()
                                        },
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.onPrimary.copy(0.8f))
                                    )
                                }
                            }
                        }

                        // Description Field - Modern style
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Description",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    elevation = CardDefaults.cardElevation(0.dp)
                                ) {
                                    BasicTextField(
                                        value = description,
                                        onValueChange = { description = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                            .heightIn(min = 80.dp),
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        maxLines = 4,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences,
                                            imeAction = ImeAction.Done
                                        ),
                                        decorationBox = { innerTextField ->
                                            if (description.isEmpty()) {
                                                Text(
                                                    text = "Add description (optional)...",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                                )
                                            }
                                            innerTextField()
                                        },
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.onPrimary.copy(0.8f))
                                    )
                                }
                            }
                        }

                        // Date & Time Section
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Time",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )

                                // Time Cards
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Start Time
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { showStartTimePicker = true },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Start Time",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = if (is24Hour) {
                                                        selectedStartTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                                                    } else {
                                                        selectedStartTime.format(DateTimeFormatter.ofPattern("hh:mm a")) // 12-hour with AM/PM
                                                    },
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    // End Time
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { showEndTimePicker = true },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "End Time",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = if (is24Hour) {
                                                        selectedEndTime.format(DateTimeFormatter.ofPattern("HH:mm"))
                                                    } else {
                                                        selectedEndTime.format(DateTimeFormatter.ofPattern("hh:mm a")) // 12-hour with AM/PM
                                                    },
                                                    style = MaterialTheme.typography.headlineSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Recurrence Section
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Recurrence",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )

                                // Recurrence Options
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        onClick = {
                                            recurrenceType = RecurrenceType.WEEKLY
                                            selectedDays = setOf()
                                        },
                                        label = { Text(text = RecurrenceType.WEEKLY.displayName,
                                            color = MaterialTheme.colorScheme.onPrimary) },
                                        selected = recurrenceType == RecurrenceType.WEEKLY,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    FilterChip(
                                        onClick = {
                                            recurrenceType = RecurrenceType.SPECIFIC_DAYS
                                        },
                                        label = { Text(RecurrenceType.SPECIFIC_DAYS.displayName,
                                            color = MaterialTheme.colorScheme.onPrimary) },
                                        selected = recurrenceType == RecurrenceType.SPECIFIC_DAYS,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                // Days Selection (when specific days is selected)
                                if (recurrenceType == RecurrenceType.SPECIFIC_DAYS) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Select Days",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            itemsIndexed(weekDays) { index, day ->
//                                            items(DayOfWeek.entries.toTypedArray()) { day ->
                                                FilterChip(
                                                    onClick = {
                                                        selectedDays = if (selectedDays.contains(day.dayName)) {
                                                            selectedDays - day.dayName
                                                        } else {
                                                            selectedDays + day.dayName
                                                        }

                                                        selectedDaysIndex = if (selectedDaysIndex.contains(index)) {
                                                            selectedDaysIndex - index
                                                        } else {
                                                            selectedDaysIndex + index
                                                        }

                                                    },
                                                    label = { Text(day.dayName) },
                                                    selected = selectedDays.contains(day.dayName),
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                                        disabledLabelColor = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                                                    ),
                                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(0.1f))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Reminder Section
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.navigationBars),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Reminder",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )

                                Box(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showReminderDropdown = true },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        elevation = CardDefaults.cardElevation(0.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Reminder",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                                )
                                                Text(
                                                    text = getReminderText(reminderMinutes),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                            Icon(
                                                Icons.Default.NotificationsActive,
                                                contentDescription = "Set Reminder",
                                                tint = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                                            )
                                        }
                                    }

                                    // Reminder Dropdown - Aligned to top-end (right side)
                                    DropdownMenu(
                                        expanded = showReminderDropdown,
                                        onDismissRequest = { showReminderDropdown = false },
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .width(200.dp),
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        val reminderOptions = listOf(0, 5, 10, 15, 30, 60, 120)
                                        reminderOptions.forEachIndexed { index, minutes ->
                                            DropdownMenuItem(
                                                text = { Text(text = getReminderText(minutes),
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                    ) },
                                                onClick = {
                                                    reminderMinutes = minutes
                                                    showReminderDropdown = false
                                                }
                                            )

                                            if(index < reminderOptions.size - 1){
                                                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(0.1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Time Picker Dialogs
    if (showStartTimePicker) {
        TimePickerDialog(
            is24Hour = is24Hour,
            onTimeSelected = { time ->
                selectedStartTime = time
                // Auto-adjust end time to be 1 hour after start time
                selectedEndTime = time.plusHours(1)
                showStartTimePicker = false
            },
            onDismiss = { showStartTimePicker = false },
            initialTime = selectedStartTime,
        )
    }

    if (showEndTimePicker) {
        TimePickerDialog(
            is24Hour = is24Hour,
            onTimeSelected = { time ->
                if (isValidEnd(selectedStartTime, time)) {
                    selectedEndTime = time
                    showEndTimePicker = false
                } else {
                    Toast.makeText(
                        context,
                        "End time must be after start time.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            },
            onDismiss = { showEndTimePicker = false },
            initialTime = selectedEndTime,
        )
    }
}

// Helper function for reminder text
fun getReminderText(minutes: Int): String {
    return when (minutes) {
        0 -> "No reminder"
        5 -> "5 minutes before"
        10 -> "10 minutes before"
        15 -> "15 minutes before"
        30 -> "30 minutes before"
        60 -> "1 hour before"
        120 -> "2 hours before"
        else -> "$minutes minutes before"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    is24Hour: Boolean,
    onTimeSelected: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
    initialTime: LocalTime,
) {
    // For 24-hour mode: 0..23
    // For 12-hour mode: store 1..12, use isAm for AM/PM
    val initialHour12 = when {
        initialTime.hour == 0 -> 12
        initialTime.hour > 12 -> initialTime.hour - 12
        else -> initialTime.hour
    }
    var selectedHour by remember { mutableIntStateOf(initialHour12) }
    var isAm by remember { mutableStateOf(initialTime.hour < 12) }

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val finalHour = if (is24Hour) {
                        selectedHour
                    } else {
                        when {
                            isAm && selectedHour == 12 -> 0
                            isAm -> selectedHour
                            !isAm && selectedHour != 12 -> selectedHour + 12
                            else -> 12
                        }
                    }
                    onTimeSelected(LocalTime.of(finalHour, 0))
                    Log.d("TimeSelected", "TimePickerDialog: $finalHour")
                }
            ) {
                Text(text = "OK", color = MaterialTheme.colorScheme.onPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel", color = MaterialTheme.colorScheme.onPrimary)
            }
        },
        title = {
            Text(
                text = "Select Hour",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Display selected time
                val displayTime = if (is24Hour) {
                    "%02d:00".format(selectedHour)

                } else {
                    val amPm = if (isAm) "AM" else "PM"
                    "%d:00 %s".format(selectedHour, amPm)                }

                Text(
                    text = displayTime,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                // Hour selector
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    val hours = if (is24Hour) (0..23).toList() else (1..12).toList()
                    items(hours) { hour ->
                        HourChip(hour, selectedHour) { selectedHour = it }
                    }
                }

                // AM / PM toggle only in 12-hour mode
                if (!is24Hour) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        val periods = listOf("AM", "PM")
                        items(periods) { period ->
                            FilterChip(
                                modifier = Modifier.padding(8.dp),
                                selected = (period == "AM" && isAm) || (period == "PM" && !isAm),
                                onClick = { isAm = period == "AM" },
                                label = { Text(period) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(0.1f))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    )
}

@Composable
private fun HourChip(hour: Int, selectedHour: Int, onSelect: (Int) -> Unit) {
    FilterChip(
        onClick = { onSelect(hour) },
        label = {
            Text(
                text = "%02d".format(hour),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        selected = selectedHour == hour,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(0.1f))
    )
}

private const val DAY_START_HOUR = 0  // 12:00 AM
private const val DAY_END_HOUR = 0    // 12:00 AM as end of day

private fun LocalTime.minutesSinceDayStart(): Int {
    val totalMinutes = hour * 60 + minute
    val baseMinutes = DAY_START_HOUR * 60
    return (totalMinutes - baseMinutes + 24 * 60) % (24 * 60)
}

private fun isValidEnd(start: LocalTime, end: LocalTime): Boolean {
    val s = start.minutesSinceDayStart()
    val e = end.minutesSinceDayStart()

    // Special exception: allow end = 12:00 AM (end of day)
    val isEndOfDay = end.hour == DAY_END_HOUR && end.minute == 0

    return e > s || isEndOfDay
}

@Composable
fun TaskDetailsOverlay(
    task: WeeklyTask,
    viewModel: WeeklyScheduleViewModel,
    onDismiss: () -> Unit
){

    val bubbleHeight = 300.dp
    var isEditing by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf(task.title)}
    var description by remember { mutableStateOf(task.description)}

    val context = LocalContext.current

    Dialog(
        onDismissRequest = {onDismiss.invoke()},
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .wrapContentHeight()
                .fillMaxWidth(0.8f)
                .fillMaxHeight(0.4f)
                .padding(2.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {


                GlassyCompletionBackground(
                    isCompleted = task.isCompleted,
                    modifier = Modifier.matchParentSize(),
                )

                // Top left corner bubble - cropped circle
                Box(
                    modifier = Modifier
                        .size(bubbleHeight / 1.5f)
                        .offset(
                            x = -(bubbleHeight * 0.2f),
                            y = -(bubbleHeight * 0.3f)
                        )
                        .background(
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.05f),
                            shape = CircleShape
                        )
                        .align(Alignment.TopStart)
                )

                // Bottom center bubble - half circle
                Box(
                    modifier = Modifier
                        .size(bubbleHeight / 2 * 0.9f)
                        .offset(
                            x = bubbleHeight / 2 * 0.35f,
                            y = bubbleHeight / 2 * 0.5f
                        )
                        .background(
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.05f),
                            shape = CircleShape
                        )
                        .align(Alignment.BottomCenter)
                )

                // completed status text
                Box(modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(15.dp)) {
                    Text(
                        text = if (task.isCompleted) "Complete ✔" else "No Activity yet!",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }

                // update icon
                Box(modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)) {
                    IconButton(
                        onClick = {
                            if(isEditing){
                                if(title.trim().isEmpty()){
                                    Toast.makeText(context, "Nameless tasks get lonely. Give it a title!", Toast.LENGTH_SHORT).show()
                                }
                                else{
                                    viewModel.updateTask(task, title, description)
                                    isEditing = !isEditing
                                }
                            }else{
                                isEditing = true
                            }


                        },
                    ) {
                        Icon(
                            imageVector = if(!isEditing) Icons.Default.Edit else Icons.Default.CheckCircle,
                            contentDescription = "edit/done",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }


                // Task content - takes available space minus button space
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 50.dp), // Add padding to create space from button
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (isEditing) {
                        BasicTextField(
                            value = title,
                            onValueChange = { title = it },
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                color = MaterialTheme.colorScheme.onPrimary,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            decorationBox = { innerTextField ->
                                if (title.isEmpty() == true) {
                                    Text(
                                        text = "Add Title",
                                        color = MaterialTheme.colorScheme.onPrimary.copy(0.6f),
                                        style = MaterialTheme.typography.titleLarge,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                innerTextField()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(8.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        BasicTextField(
                            value = if(description.isNullOrEmpty()) "" else description.toString(),
                            onValueChange = { description= it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            decorationBox = { innerTextField ->
                                if (description.isNullOrEmpty() == true) {
                                    Text(
                                        text = "Add Description(optional)",
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f),
                                        style = MaterialTheme.typography.bodyLarge,
                                        textAlign = TextAlign.Center
                                    )
                                }
                                innerTextField()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(8.dp)
                        )
                    } else {
                        Text(
                            text = task.title,
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (!task.description.isNullOrBlank()) {

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = task.description.toString(),
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun GlassyCompletionBackground(
    isCompleted: Boolean,
    modifier: Modifier = Modifier,
    baseColor: Color = Color.Transparent,
    cardColor: Color = MaterialTheme.colorScheme.surface
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(baseColor)
    ) {
        if (isCompleted) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cornerRadius = CornerRadius(12.dp.toPx())

                // Detect theme based on card color luminance
                val isLightTheme = cardColor.luminance() > 0.5f

                // Use contrasting glass colors
                val glassColor = if (isLightTheme) {
                    // Light theme (light card) -> use dark glass effect
                    Color.Gray.copy(alpha = 0.15f)
                } else {
                    // Dark theme (dark card) -> use light glass effect
                    Color.Black.copy(alpha = 0.15f)
                }

                // Base frosted glass layer
                drawRoundRect(
                    color = glassColor,
                    size = size,
                    cornerRadius = cornerRadius
                )

                // Add glossy border effect with gradient
                val glossyBorderGradient = if (isLightTheme) {
                    // Light theme -> gradient from light to dark
                    Brush.sweepGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.8f),
                            Color.Black.copy(alpha = 0.3f),
                            Color.Black.copy(alpha = 0.6f),
                            Color.Black.copy(alpha = 0.2f),
                            Color.Black.copy(alpha = 0.8f)

                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f)
                    )
                } else {
                    // Dark theme -> gradient from bright to dim white
                    Brush.sweepGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.8f),
                            Color.White.copy(alpha = 0.3f),
                            Color.White.copy(alpha = 0.6f),
                            Color.White.copy(alpha = 0.2f),
                            Color.White.copy(alpha = 0.8f)
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f)
                    )
                }

                // Draw glossy border
                drawRoundRect(
                    brush = glossyBorderGradient,
                    size = size,
                    cornerRadius = cornerRadius,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Add inner rim highlight for extra glossiness
                val innerRimGradient = if (isLightTheme) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.4f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.2f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.5f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.3f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                }

                drawRoundRect(
                    brush = innerRimGradient,
                    size = Size(size.width - 4.dp.toPx(), size.height - 4.dp.toPx()),
                    topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Adjust highlight colors and intensities based on theme
                val highlightColor = if (isLightTheme) {
                    // Light theme -> use white highlights for contrast
                    Color.Gray
                } else {
                    // Dark theme -> use white highlights (glass reflection)
                    Color.Black
                }

                val strongHighlight = if (isLightTheme) 0.4f else 0.5f
                val mediumHighlight = if (isLightTheme) 0.2f else 0.3f
                val weakHighlight = if (isLightTheme) 0.1f else 0.2f

                // Primary diagonal highlight (top-left to center)
                val primaryHighlight = Brush.linearGradient(
                    colors = listOf(
                        highlightColor.copy(alpha = strongHighlight),
                        highlightColor.copy(alpha = weakHighlight),
                        Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.6f, size.height * 0.6f)
                )

                drawRoundRect(
                    brush = primaryHighlight,
                    size = size,
                    cornerRadius = cornerRadius
                )

                // Secondary shine along top edge
                val topShine = Brush.verticalGradient(
                    colors = listOf(
                        highlightColor.copy(alpha = mediumHighlight),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.3f
                )

                drawRoundRect(
                    brush = topShine,
                    size = Size(size.width, size.height * 0.3f),
                    topLeft = Offset.Zero,
                    cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                )

                // Left edge highlight
                val leftShine = Brush.horizontalGradient(
                    colors = listOf(
                        highlightColor.copy(alpha = mediumHighlight * 0.8f),
                        Color.Transparent
                    ),
                    startX = 0f,
                    endX = size.width * 0.2f
                )

                drawRoundRect(
                    brush = leftShine,
                    size = Size(size.width * 0.2f, size.height),
                    topLeft = Offset.Zero,
                    cornerRadius = cornerRadius
                )
            }
        }
    }
}

