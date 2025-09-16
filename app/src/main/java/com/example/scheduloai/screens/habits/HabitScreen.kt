package com.example.scheduloai.screens.habits


import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.scheduloai.model.habitModel.CalendarDay
import com.example.scheduloai.navigation.Screen
import com.example.scheduloai.screens.goals.LocalSelectedGoalId
import java.time.LocalDate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.scheduloai.R
import com.example.scheduloai.components.BottomNavigationBar
import com.example.scheduloai.screens.habitTemplate.CardTitleAndEmoji
import com.example.scheduloai.screens.habitTemplate.ColorSelection
import com.example.scheduloai.components.CustomDatePickerDialog
import com.example.scheduloai.screens.habitTemplate.CustomDaysSelector
import com.example.scheduloai.components.DelayedEmptyShowBody
import com.example.scheduloai.screens.habitTemplate.EndOnDate
import com.example.scheduloai.screens.habitTemplate.FrequencySelector
import com.example.scheduloai.components.MaterialTimePickerDialog
import com.example.scheduloai.screens.habitTemplate.ReminderSelection
import com.example.scheduloai.screens.habitTemplate.StartOnDate
import com.example.scheduloai.components.TopAppBar
import com.example.scheduloai.data.entity.Habit
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType
import com.example.scheduloai.reminderWorkSpace.ReminderViewModel
import com.example.scheduloai.screens.habitTemplate.HabitTemplateScreen
import com.example.scheduloai.screens.habitTemplate.HabitTemplateScreenViewModel
import com.example.scheduloai.screens.settings.SettingScreenViewModel
import com.example.scheduloai.utils.ColorList
import com.example.scheduloai.utils.UserPreferences
import com.example.scheduloai.utils.convertTo12HourFormat
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter
import java.util.Locale

val LocalSelectedHabitId = compositionLocalOf<String?> { null }

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(
    navController: NavController,
    habitViewModel: HabitsScreenViewModel = hiltViewModel(),
    habitTemplateViewModel: HabitTemplateScreenViewModel = hiltViewModel(),
    reminderViewModel: ReminderViewModel = hiltViewModel(),
    settingScreenViewModel: SettingScreenViewModel = hiltViewModel()

){

    var showAddHabitTemplate by remember { mutableStateOf(false) }
    var showUpdateHabitOverlay by remember { mutableStateOf(false) }


    Scaffold(
        topBar = {
            TopAppBar(
                screenLabel = Screen.Habits.title,
                isActionIcon = true
            ) {
                showAddHabitTemplate = true
            }
        },
        bottomBar = {
            BottomNavigationBar(navController = navController)
        },
        containerColor = Color.Transparent // Optional
    ) { paddingValues ->

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = Color.Transparent
        ) {
            HabitScreenContent(
                habitScreenViewModel = habitViewModel,
                reminderViewModel = reminderViewModel,
                onAddClick = {showAddHabitTemplate = true},
                onEditScreen = {showUpdateHabitOverlay = true}
            )
        }
    }

    if (showAddHabitTemplate) {
        HabitTemplateScreen(
            habitScreenViewModel = habitViewModel,
            habitTemplateScreenViewModel = habitTemplateViewModel,
            reminderViewModel = reminderViewModel,
            settingScreenViewModel = settingScreenViewModel,
            onDismiss = { showAddHabitTemplate = false }
        )
    }

    if(showUpdateHabitOverlay){
        UpdateHabitOverlay(
            onDismiss = {showUpdateHabitOverlay = false},
            habitViewModel = habitViewModel,
            reminderViewModel = reminderViewModel)
    }

}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun HabitScreenContent(
    habitScreenViewModel: HabitsScreenViewModel,
    reminderViewModel: ReminderViewModel,
    onAddClick: () -> Unit,
    onEditScreen: () -> Unit
) {

    Column {

        val selectedDate by habitScreenViewModel.selectedDate.collectAsStateWithLifecycle()
        val listOfHabits by habitScreenViewModel.habits.collectAsStateWithLifecycle()


        // Step 1: Get current day in short form, e.g., "Mon", "Tue"
        val currentDay = selectedDate.dayOfWeek.name
            .take(3)
            .lowercase()
            .replaceFirstChar { it.uppercase() }


        // Step 2: Filter the habits
        val filteredHabits = remember(listOfHabits, currentDay) {
            listOfHabits.filter { habit ->
                val days = habit.listOfCustomDay
                days.isEmpty() || days.any { it.equals(currentDay, ignoreCase = true) }
            }
        }

        HabitCalendarRow(
            viewModel = habitScreenViewModel,
            selectedDate = selectedDate,
            onDateSelected = {newDate ->
                habitScreenViewModel.setSelectedDate(newDate)
                habitScreenViewModel.loadHabitsByDate(newDate)
            }
        )

        MainContent(
            modifier = Modifier,
            listOfHabits = filteredHabits,
            currentDate = selectedDate,
            habitScreenViewModel = habitScreenViewModel,
            reminderScreenViewModel = reminderViewModel,
            onAddClick = {onAddClick.invoke()},
            onEditScreen = {onEditScreen.invoke()}
        )
    }

}


@Composable
fun HabitCalendarRow(
    viewModel: HabitsScreenViewModel,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {

    val calendarDays = viewModel.getCalendarUi()

    val listState = rememberLazyListState()

    val today = LocalDate.now()
    val todayIndex = calendarDays.indexOfFirst { it.date == today }

    LaunchedEffect(Unit) {
        if (todayIndex != -1) {
            // Center today in the screen
            val visibleItems = listState.layoutInfo.visibleItemsInfo.size
            val centerOffset = (visibleItems / 2).coerceAtLeast(0) - 1
            listState.scrollToItem((todayIndex - centerOffset).coerceAtLeast(0))
        }
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        state = listState
    ) {
        items(calendarDays) { day ->
            CalendarDayItem(
                calendarDay = CalendarDay(
                    date = day.date,
                    isSelected = day.date == selectedDate,
                    isToday = day.date == LocalDate.now(),
                    isCompleted = false, // from the database,
                    count = 0.0

                ),

                onClick = {
                    viewModel.setSelectedDate(day.date)
                    onDateSelected(day.date)
                }
            )
        }
    }
}

@Composable
fun CalendarDayItem(
    calendarDay: CalendarDay,
    onClick: () -> Unit
) {
    val outerBackgroundColor by animateColorAsState(
        targetValue = when {
            calendarDay.isSelected -> MaterialTheme.colorScheme.primary
            calendarDay.isToday -> MaterialTheme.colorScheme.onTertiaryContainer
            else -> Color.Transparent
        },
        animationSpec = tween(300)
    )

    val textColor = if (calendarDay.isSelected ) Color.White else MaterialTheme.colorScheme.onPrimary.copy(0.6f)

    Column(
        modifier = Modifier
            .padding(horizontal = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(outerBackgroundColor)
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Day name (e.g., "Mon")
        Text(
            text = calendarDay.date.dayOfWeek.name.take(3),
            style = MaterialTheme.typography.bodySmall,
            color = textColor
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Circular date background
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = calendarDay.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (calendarDay.isToday) FontWeight.Bold else FontWeight.Normal
                ),
                color = textColor

            )
        }
    }
}



@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun MainContent(
    habitScreenViewModel: HabitsScreenViewModel,
    modifier: Modifier = Modifier,
    listOfHabits: List<Habit>,
    currentDate: LocalDate,
    onAddClick: () -> Unit,
    onEditScreen: () -> Unit,
    reminderScreenViewModel: ReminderViewModel,
){

    // Keep track of which habits have their delete buttons showing
    val showDeleteMap = remember { mutableStateMapOf<String, Boolean>() }

    // Track the currently selected habit for detailed view
    var selectedHabit by remember { mutableStateOf<Habit?>(null) }

    // Track the selected habit ID to fade the corresponding card
    var selectedHabitId by remember { mutableStateOf<String?>(null) }

    Surface(modifier = modifier.fillMaxSize(),
        color = Color.Transparent) {

        if(listOfHabits.isEmpty() && currentDate >= LocalDate.now() ){
            DelayedEmptyShowBody(image = painterResource(R.drawable.habit_icon),
                screenTitle = "There are no habits yet...",
                buttonLabel = "Create New Habit"
            ){
                onAddClick.invoke()
            }


        }else{
            CompositionLocalProvider(LocalSelectedHabitId provides selectedHabitId) {

                Box(modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp)){
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(items = listOfHabits) { habit ->

                            var reminder by remember {  mutableStateOf<Reminder>(Reminder(id = 0, type = ReminderType.HABIT, title = "")) }

                            LaunchedEffect(habit.id) {
                                reminder = reminderScreenViewModel.getReminderByIdAndType(
                                    id = habit.id,
                                    type = ReminderType.HABIT
                                )
                            }

                            SwipeableHabitCard(
                                viewModel = habitScreenViewModel,
                                habit = habit,
                                showDelete = showDeleteMap[habit.id.toString()] == true,
                                onDeleteStateChange = { isShowing ->
                                    showDeleteMap[habit.id.toString()] = isShowing
                                },
                                onDelete = {habitId ->
                                    // Remove the goal from the map before removing it from the list
                                    showDeleteMap.remove(habit.id.toString())
                                    // remove the goal from the list

                                    habitScreenViewModel.deleteHabitById(habitId, selectedDate = currentDate)
                                    reminderScreenViewModel.deleteReminder(reminder = reminder)


                                },
                                onCardClick = {
                                    // Show detailed view when card is clicked
                                    selectedHabit = habit
                                    selectedHabitId = habit.id.toString()
                                },
                                currentDate = currentDate
                            )


                        }
                    }
                }




                // Show detailed goal view when a goal is selected
                selectedHabit?.let { habit ->
                    HabitDetailDialog(
                        habit = habit,
                        date = currentDate,
                        viewModel = habitScreenViewModel,
                        onDismiss = {
                            selectedHabit = null
                            selectedHabitId = null
                        },
                        onEditClick = {
                            onEditScreen.invoke()
                        }
                    )
                }
            }
        }


    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeableHabitCard(
    viewModel: HabitsScreenViewModel,
    habit : Habit,
    currentDate: LocalDate,
    showDelete: Boolean,
    onDeleteStateChange: (Boolean) -> Unit,
    onDelete: (Int) -> Unit,
    onCardClick: () -> Unit
) {

    val todayDate = LocalDate.now()
    val isFuture = currentDate > todayDate


    // Get the currently selected habit ID from the parent
    val selectedHabitId = remember { mutableStateOf<String?>(null) }.apply {
        this.value = LocalSelectedGoalId.current
    }

    // Determine if this card is selected
    val isSelected = selectedHabitId.value == habit.id.toString()

    // Animate the offset when showing delete option
    val offsetX by animateDpAsState(
        targetValue = if (showDelete) (-80).dp else 0.dp,
        label = "card_offset_animation"
    )

    // Animate the scale of the delete button
    val deleteButtonScale by animateFloatAsState(
        targetValue = if (showDelete) 1f else 0f,
        label = "delete_button_scale_animation"
    )

    // Animate the alpha for the card when selected
    val cardAlpha by animateFloatAsState(
        targetValue = if (isSelected) 0.5f else 1f,  // 50% opacity when selected
        label = "card_alpha_animation"
    )

    // Reconfirm with the user to actually delete the habit
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxWidth()
//            .padding(horizontal = 12.dp, vertical = 15.dp)
    ) {
        // Delete button (positioned on the right)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
        ) {
            IconButton(
                onClick = {

                    showDeleteDialog = true
                          },
                modifier = Modifier
                    .scale(deleteButtonScale)
                    .size(30.dp)
                    .background(Color(0xFFB3261E), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Goal",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        val interactionSource = remember { MutableInteractionSource() }

        // The actual Habit card
        Card(
            modifier = Modifier
                .padding(vertical = 6.dp, horizontal = 5.dp)
                .fillMaxWidth()
                .offset(x = offsetX)
                .graphicsLayer {
                    // Apply a single consistent fade effect to the entire card
                    alpha = cardAlpha
                }
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = !isFuture,
                    onClick = {
                        // Regular click closes the delete option or opens detail view
                        if (showDelete) {
                            onDeleteStateChange(false)
                        } else {
                            onCardClick()
                        }
                    },
                    onLongClick = {
                        // Long press toggles delete option only if not already showing
                        if (!showDelete) {
                            onDeleteStateChange(true)
                        }
                    }
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if(!isFuture) Color(habit.color).copy(alpha = 0.8f) else Color(habit.color).copy(alpha = 0.3f)
            )
        ) {
            Box(modifier = Modifier
                .fillMaxWidth()

            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    // Implementation of GoalCard content
                    HabitCard(
                        habit = habit,
                        viewModel = viewModel,
                        currentDate = currentDate,
                        isToday = !isFuture,
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false
                onDeleteStateChange(false) },
            title = { Text( text = "Delete Habit", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Medium)
                    },
            text = { Text(text =
                "Are you sure you want to delete this habit?\n\n" +
                        "All progress and history related to this habit will also be permanently deleted.",
                color = MaterialTheme.colorScheme.onPrimary.copy(0.6f),

            ) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(habit.id)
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
                    onDeleteStateChange(false)
                }) {
                    Text( text = "Cancel",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

}

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun UpdateHabitOverlay(
    onDismiss: () -> Unit = {},
    habitViewModel: HabitsScreenViewModel,
    reminderViewModel: ReminderViewModel,
){
    var visibleInternal by remember { mutableStateOf(false) }
    var triggerDismiss by remember { mutableStateOf(false) }

    // ✅ Start animation when composable is added
    LaunchedEffect(Unit) {
        visibleInternal = true
    }

    // ✅ Animate and delay before removing from composition
    LaunchedEffect(triggerDismiss) {
        if (triggerDismiss) {
            delay(400)
            onDismiss()
            triggerDismiss = false
        }
    }

    val cardOffset by animateDpAsState(
        targetValue = if (visibleInternal) 0.dp else 1000.dp,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "card_slide"
    )

    val overlayAlpha by animateFloatAsState(
        targetValue = if (visibleInternal) 1f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "overlay_alpha"
    )

    fun animateDismiss() {
        visibleInternal = false
        triggerDismiss = true
    }

    // Reset form when overlay becomes invisible
    LaunchedEffect(Unit) {
        visibleInternal = true
    }


    BackHandler {
        Log.d("BACK_HANDLER", "Back pressed in overlay")
        animateDismiss()  // dismiss safely
    }

    // Get the selected habit from the view model
    val selectedHabit by habitViewModel.selectedHabit.collectAsState()

    // If no habit is selected, dismiss the overlay
    if (selectedHabit == null) {
        LaunchedEffect(Unit) {
            animateDismiss()
        }
        return
    }

    // Form state variables
    var habitTitle by remember { mutableStateOf(selectedHabit!!.title) }
    var habitIcon by remember { mutableStateOf(selectedHabit!!.icon) }
    var selectedFrequency by remember { mutableStateOf(selectedHabit!!.repeat) }
    var color by remember { mutableLongStateOf(selectedHabit!!.color) }
    var selectedDays by remember { mutableStateOf(selectedHabit!!.listOfCustomDay) }

    // Date handling
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM dd, yyyy") }
    var startDate by remember { mutableStateOf(LocalDate.parse(selectedHabit!!.startDate)) }
    var endDate by remember { mutableStateOf<LocalDate?>(selectedHabit!!.endDate?.let { LocalDate.parse(it) }) }
    var reminderTime by remember { mutableStateOf(selectedHabit!!.reminderTime) }


    // UI state
    var expanded by remember { mutableStateOf(false) }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }


    var editState = remember { mutableStateOf(false) }

    val frequencyOptions = listOf("Every Day", "Every Week", "Every Month", "Custom Days")
    val fullDayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val habitColors = ColorList.listOfBrightColor

    val keyboardController = LocalSoftwareKeyboardController.current

    val defaultTimeFormat = UserPreferences.getTimeFormatOnce(LocalContext.current)
    val is24Hour = defaultTimeFormat == "24 Hour"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = overlayAlpha * 0.2f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = visibleInternal && !triggerDismiss
            ) { animateDismiss() }
    ){
        Card(modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.95f)
            .align(Alignment.BottomCenter)
            .offset(x = cardOffset)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* Prevent dismiss when clicking on card */ },
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
        ) {
            Column {
                val listState = rememberScrollState()

                val isScrolled = remember {
                    derivedStateOf {
                        listState.value > 0
                    }
                }

                // Header - Similar to AddTaskOverlay
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = if (isScrolled.value) MaterialTheme.colorScheme.surface else Color.Transparent)
                            .padding(vertical = 10.dp, horizontal = 20.dp)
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
                            text = "Update habit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.onPrimary,

                        )

                        // Save button (right aligned)
                        Card(
                            modifier = Modifier
                                .clickable {
                                    keyboardController?.hide()

                                    val updatedHabit = Habit(
                                        id = selectedHabit!!.id,
                                        title = habitTitle,
                                        icon = habitIcon,
                                        repeat = selectedFrequency,
                                        color = color,
                                        startDate = startDate.toString(),
                                        endDate = endDate?.toString(),
                                        reminderTime = reminderTime,
                                        listOfCustomDay = selectedDays
                                    )
                                    habitViewModel.updateHabit(updatedHabit)

                                    if (reminderTime.isNotEmpty()) {

                                        val reminder = Reminder(
                                            id = selectedHabit!!.id,
                                            type = ReminderType.HABIT,
                                            title = habitTitle,
                                            triggerTime = reminderTime,
                                        )

                                        reminderViewModel.addReminder(reminder)
                                    }

                                    animateDismiss()
                                }
                                .align(Alignment.CenterEnd)
                                .clip(RoundedCornerShape(5.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = "Save",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Horizontal line
                if (isScrolled.value) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(state = listState)
                        .padding(30.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Emoji + Title
                    CardTitleAndEmoji(
                        title = habitTitle,
                        emoji = habitIcon,
                        editState = editState,
                        onTitleChange = { newTitle, currentTitle ->
                            habitTitle = if (newTitle.isEmpty()) {
                                currentTitle
                            } else {
                                newTitle
                            }
                        },
                        onEditClick = {
                            editState.value = !editState.value
                        }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    FrequencySelector(
                        selectedFrequency = selectedFrequency,
                        onFrequencyChange = { selectedFrequency = it },
                        frequencyOptions = frequencyOptions,
                        expanded = expanded,
                        onExpandedChange = {expanded = it}
                    )

                    if (selectedFrequency == "Custom Days") {
                        CustomDaysSelector(
                            fullDayNames = fullDayNames,
                            selectedDays = selectedDays,
                            onSelectDays = { selectedDays = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))


                    // Select Start Date
                    StartOnDate(
                        startDate = startDate,
                        dateFormatter = dateFormatter,
                        showStartDatePicker = { showStartDatePicker = true }
                    )

                    if (showStartDatePicker) {
                        CustomDatePickerDialog(
                            initialDate = startDate,
                            onDateSelected = {
                                startDate = it
                            },
                            onDismiss = { showStartDatePicker = false }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Select End Date
                    EndOnDate(
                        isEndDateEnabled = endDate != null,
                        dateFormatter = dateFormatter,
                        endDate = endDate,
                        onEndDateSelect = { showEndDatePicker = it },
                        onEndDateDisable = {endDate = null}
                    )

                    if (showEndDatePicker) {
                        CustomDatePickerDialog(
                            initialDate = endDate ?: LocalDate.now(),
                            onDateSelected = {
                                endDate = it
                            },
                            onDismiss = { showEndDatePicker = false }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    ReminderSelection(
                        reminderTime = if(is24Hour) reminderTime else convertTo12HourFormat(reminderTime),
                        showTimePicker = {showTimePicker = it})

                    if (showTimePicker) {
                        MaterialTimePickerDialog(
                            is24Hour = is24Hour,
                            onTimeSelected = {
                                    hour, minute ->
                                reminderTime = String.format(Locale.US, "%02d:%02d", hour, minute)},
                            onDismiss = { showTimePicker = false },
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    ColorSelection(habitColors = habitColors) {
                        color = it
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}




