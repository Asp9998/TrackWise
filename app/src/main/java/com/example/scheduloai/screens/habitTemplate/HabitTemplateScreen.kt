package com.example.scheduloai.screens.habitTemplate

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.scheduloai.components.CustomDatePickerDialog
import com.example.scheduloai.components.MaterialTimePickerDialog
import com.example.scheduloai.data.entity.Habit
import com.example.scheduloai.model.habitModel.HabitDetails
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType
import com.example.scheduloai.reminderWorkSpace.ReminderViewModel
import com.example.scheduloai.screens.habits.HabitsScreenViewModel
import com.example.scheduloai.screens.settings.SettingScreenViewModel
import com.example.scheduloai.utils.ColorList
import com.example.scheduloai.utils.convertTo12HourFormat
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun HabitTemplateScreen(
    onDismiss: () -> Unit,
    habitScreenViewModel: HabitsScreenViewModel = hiltViewModel(),
    habitTemplateScreenViewModel: HabitTemplateScreenViewModel = hiltViewModel(),
    reminderViewModel: ReminderViewModel = hiltViewModel(),
    settingScreenViewModel: SettingScreenViewModel = hiltViewModel()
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

    // Reset form when overlay becomes invisible
    LaunchedEffect(Unit) {
        visibleInternal = true
    }

    val listOfHabitSection = habitTemplateScreenViewModel.getAllHabitSection()

    var showAddHabitOverlay by remember { mutableStateOf(false) }

    var habitDetails by remember { mutableStateOf(HabitDetails(
        title = "",
        emoji = "",
        description = "",
        type = "",
        repeat = "",
        goalNumber = 0,
        goalUnit = "",
        startOn = "",
        endOn = "",
        notificationTime = "",
        color = 0
    )) }

    BackHandler {
        animateDismiss() // This will close the overlay instead of exiting the app
    }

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
            .offset(y = cardOffset)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { /* Prevent dismiss when clicking on card */ },
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
        ){
            Column{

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
                            .background(color = if (isScrolled.value) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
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
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        // Title (center aligned)
                        Text(
                            text = "Habit Template",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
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
                        .verticalScroll(state = listState)
                        .padding(bottom = 16.dp, top = 16.dp)
                ) {

                    CreateCustomHabit(
                        onAddHabitClick = {
                            habitDetails = it
                            showAddHabitOverlay = true
                        }
                    )

                    listOfHabitSection.forEach {section ->
                        GroupedHabitsSection(
                            title = section.title,
                            habits = section.habits,
                            onAddHabitClick = {
                                habitDetails = it
                                showAddHabitOverlay = true
                            }
                        )
                    }
                }
            }
        }
    }


    if(showAddHabitOverlay){
        AddHabitDetailPopup(
            habit = habitDetails,
            onDismiss = { showAddHabitOverlay = false },
            habitScreenViewModel = habitScreenViewModel,
            reminderViewModel = reminderViewModel,
            settingScreenViewModel = settingScreenViewModel
        )
    }
}


@Composable
fun GroupedHabitsSection(title: String,
                         habits: List<HabitDetails>,
                         onAddHabitClick: (HabitDetails) -> Unit
) {


    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp, horizontal = 16.dp)) {

        Text(
            text = title.toUpperCase(Locale.ROOT),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Light,
            modifier = Modifier.padding(start = 20.dp, bottom = 2.dp),
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Transparent),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                habits.forEachIndexed { index, habit ->
                    CardForEachHabit(habit = habit,
                        onAddHabitClick = {onAddHabitClick.invoke(it)})

                    if (index < habits.lastIndex) {
                        HorizontalDivider(modifier = Modifier
                            .padding(start = 48.dp)
                            .heightIn(1.dp),
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f))
                    }
                }

            }
        }
    }
}




@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun AddHabitDetailPopup(
    habit: HabitDetails,
    onDismiss: () -> Unit,
    habitScreenViewModel: HabitsScreenViewModel,
    reminderViewModel: ReminderViewModel,
    settingScreenViewModel: SettingScreenViewModel
) {

    // animation variables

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

    fun animateDismiss() {
        visibleInternal = false
        triggerDismiss = true
    }

    // Reset form when overlay becomes invisible
    LaunchedEffect(Unit) {
        visibleInternal = true
    }


    var expanded by remember { mutableStateOf(false) }

    val frequencyOptions = listOf("Every Day", "Every Week", "Every Month", "Custom Days")

    var selectedFrequency by remember { mutableStateOf(frequencyOptions[0]) }

    val fullDayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM dd, yyyy") }
    val today = remember { LocalDate.now() }

    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }


    // habitDetails save to database
    var habitTitle by rememberSaveable { mutableStateOf(habit.title) }
    var color by rememberSaveable { mutableLongStateOf(0xFF4CAF50) }
    var startOnDate by rememberSaveable { mutableStateOf(today) }
    var endOnDate by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var reminderTime by rememberSaveable { mutableStateOf<String>("12:00") }
    var selectedDays by remember { mutableStateOf(setOf<String>()) }

    var uuid = UUID.randomUUID().hashCode()

    val habitColors = ColorList.listOfBrightColor

    val keyboardController = LocalSoftwareKeyboardController.current

    val defaultTimeFormat = settingScreenViewModel.defaultTimeFormat.collectAsState().value
    val is24Hour = defaultTimeFormat == "24 Hour"


    BackHandler {
        animateDismiss() // This will close the overlay instead of exiting the app
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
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

                // Header
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = if (isScrolled.value) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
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
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        // Title (center aligned)
                        Text(
                            text = "Add Habit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.onPrimary
                        )


                        // Save button (right aligned)
                        Card(
                            modifier = Modifier
                                .clickable {

                                    keyboardController?.hide()

                                    val habit = Habit(
                                        id = uuid,
                                        title = habitTitle,
                                        icon = habit.emoji,
                                        repeat = selectedFrequency,
                                        color = color,
                                        startDate = startOnDate.toString(),
                                        endDate = endOnDate?.toString(),
                                        reminderTime = reminderTime,
                                        listOfCustomDay = selectedDays
                                    )
                                    habitScreenViewModel.addHabit(habit)

                                    if(reminderTime.isNotEmpty()){

                                        val reminder = Reminder(
                                            id = uuid,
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

                var editState = remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier

                        .verticalScroll(state = listState)
                        .padding(30.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {


                    // Emoji + Title
                    CardTitleAndEmoji(
                        title = habitTitle,
                        emoji = habit.emoji,
                        editState = editState,
                        onTitleChange = { newTitle, currentTitle ->
                            habitTitle = if (newTitle.isEmpty()) {
                                currentTitle
                            } else {
                                newTitle
                            }
                        },
                        onEditClick = { editState.value = !editState.value }
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    FrequencySelector(
                        selectedFrequency = selectedFrequency,
                        onFrequencyChange = { selectedFrequency = it },
                        frequencyOptions = frequencyOptions,
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    )

                    if (selectedFrequency == "Custom Days") {
                        CustomDaysSelector(
                            fullDayNames = fullDayNames,
                            selectedDays = selectedDays,
                            onSelectDays = {

                                selectedDays = it
                            }
                        )

                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Select Start Date
                    StartOnDate(
                        startDate = startOnDate,
                        dateFormatter = dateFormatter,
                        showStartDatePicker = { showStartDatePicker = it })

                    if (showStartDatePicker) {
                        CustomDatePickerDialog(
                            onDateSelected = {
                                startOnDate = it
                            },
                            onDismiss = { showStartDatePicker = false }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Select End Date

                    EndOnDate(
                        dateFormatter = dateFormatter,
                        endDate = endOnDate,
                        onEndDateSelect = {
                            showEndDatePicker = it
                        },
                        onEndDateDisable = {endOnDate = null}
                    )


                    if (showEndDatePicker) {
                        CustomDatePickerDialog(
                            onDateSelected = {
                                endOnDate = it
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



