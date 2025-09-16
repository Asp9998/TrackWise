package com.example.scheduloai.screens.goals

import android.app.Activity
import android.os.Build
import android.util.Log
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scheduloai.components.CustomDatePickerDialog
import com.example.scheduloai.data.entity.Goal
import com.example.scheduloai.data.entity.Step
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType
import com.example.scheduloai.reminderWorkSpace.ReminderViewModel
import com.example.scheduloai.utils.convertDateString
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@Composable
fun CustomStepProgressIndicator(
    totalSteps: Int,
    completedSteps: Int,
    progressPercentage: Int) {


    // Linear progress bar with rounded corners and centered percentage
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp) // Increased height to accommodate text
            .clip(RoundedCornerShape(16.dp)) // Rounded corners
            .background(MaterialTheme.colorScheme.secondaryContainer), // Light gray background
        contentAlignment = Alignment.Center
    ) {
        // Animated progress fill (left to right)
        val animatedProgress by animateFloatAsState(
            targetValue = if (totalSteps > 0) completedSteps.toFloat() / totalSteps else 0f,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            label = "progress"
        )

        // Progress fill that starts from left with rounded corners
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .clip(RoundedCornerShape(16.dp)) // Same rounded corners as outer box
                .background(MaterialTheme.colorScheme.inverseOnSurface) // Green progress color
                .align(Alignment.CenterStart)
        )

        // Centered percentage text
        Text(
            text = "$progressPercentage% complete",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@RequiresApi(Build.VERSION_CODES.S)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalOverlay(
    goalScreenViewModel: GoalScreenViewModel,
    reminderViewModel: ReminderViewModel,
    onDismiss: () -> Unit,
) {

    var uuid = UUID.randomUUID().hashCode()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priorityOption by remember { mutableStateOf("Medium") }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var stepText by remember { mutableStateOf("") }

    val keyboardController = LocalSoftwareKeyboardController.current

    val draftSteps by goalScreenViewModel.draftSteps.collectAsState()

    val priorityOptions = listOf("Low", "Medium", "High")
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

    var visibleInternal by remember { mutableStateOf(false) }
    var triggerDismiss by remember { mutableStateOf(false) }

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

    // Reset form when overlay becomes invisible
    LaunchedEffect(Unit) {
        visibleInternal = true
    }

    // Reset the form when the overlay is removed from composition
    DisposableEffect(Unit) {
        onDispose {
            title = ""
            description = ""
            priorityOption = "Medium"
            selectedDate = LocalDate.now()
            stepText = ""
            goalScreenViewModel.resetDraftSteps()
        }
    }

    // Validation
    val isValidForm = title.isNotBlank() && description.isNotBlank() && draftSteps.isNotEmpty()


    BackHandler {
        animateDismiss() // This will close the overlay instead of exiting the app
    }

    val activity = LocalActivity.current as Activity

    // ✅ No-lift for this screen only
    DisposableEffect(Unit) {
        val window = activity.window
        val oldMode = window.attributes.softInputMode
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        onDispose {
            window.setSoftInputMode(oldMode)
        }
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
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 24.dp
                )
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val listState = rememberLazyListState()

                    val isScrolled = remember {
                        derivedStateOf {
                            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
                        }
                    }

                    // Header - Similar to AddTaskOverlay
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
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }

                            // Title (center aligned)
                            Text(
                                text = "Add Goal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.align(Alignment.Center)
                            )

                            // Save button
                            Card(
                                modifier = Modifier
                                    .clickable {
                                        keyboardController?.hide()
                                        if (isValidForm) {
                                            val newGoal = Goal(
                                                id = uuid,
                                                title = title,
                                                description = description,
                                                priority = priorityOption,
                                                deadline = selectedDate.toString(),
                                                isCompleted = false
                                            )
                                            goalScreenViewModel.saveGoal(newGoal)
                                            goalScreenViewModel.saveStepList(
                                                goalId = uuid,
                                                steps = draftSteps
                                            )

                                            val reminder = Reminder(
                                                id = uuid,
                                                type = ReminderType.GOAL,
                                                title = title,
                                            )

                                            reminderViewModel.addReminder(reminder)

                                            animateDismiss()
                                        } else {
                                            when {
                                                title.isBlank() -> Toast.makeText(
                                                    context,
                                                    "Please enter a title",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                                description.isBlank() -> Toast.makeText(
                                                    context,
                                                    "Please enter a description",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                                draftSteps.isEmpty() -> Toast.makeText(
                                                    context,
                                                    "Please add at least one step",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    }
                                    .align(Alignment.CenterEnd)
                                    .clip(RoundedCornerShape(5.dp)),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isValidForm) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(0.5f),
                                    disabledContainerColor = MaterialTheme.colorScheme.primary.copy(0.5f)
                                ),
                                shape = RoundedCornerShape(5.dp)
                            ) {
                                Text(
                                    text = "Save",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isValidForm) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimary.copy(0.6f),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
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
//                            .imePadding()
                            .weight(1f)
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Title Field - Modern style like AddTaskOverlay
                        item {

                            Spacer(modifier = Modifier.height(10.dp))


                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Goal Title",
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
                                        keyboardActions = KeyboardActions.Default,
                                        decorationBox = { innerTextField ->
                                            if (title.isEmpty()) {
                                                Text(
                                                    text = "Enter goal title...",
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

                        // Description Field - Modern style like AddTaskOverlay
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
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences,
                                            imeAction = ImeAction.Done
                                        ),
                                        maxLines = 4,
                                        decorationBox = { innerTextField ->
                                            if (description.isEmpty()) {
                                                Text(
                                                    text = "Describe your goal in detail...",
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

                        // Priority Selection
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Priority Level",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )


                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    priorityOptions.forEach { option ->
                                        val isSelected = priorityOption == option
                                        val (backgroundColor, textColor, borderColor) = when (option) {
                                            "High" -> Triple(
                                                if (isSelected) Color(0xFFFFEBEE) else Color.Transparent,
                                                if (isSelected) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onPrimary.copy(0.6f),
                                                if (isSelected) Color(0xFFD32F2F) else Color.Gray.copy(alpha = 0.3f)
                                            )
                                            "Medium" -> Triple(
                                                if (isSelected) Color(0xFFFFF3E0) else Color.Transparent,
                                                if (isSelected) Color(0xFFF57C00) else MaterialTheme.colorScheme.onPrimary.copy(0.6f),
                                                if (isSelected) Color(0xFFF57C00) else Color.Gray.copy(alpha = 0.3f)
                                            )
                                            else -> Triple(
                                                if (isSelected) Color(0xFFE8F5E8) else Color.Transparent,
                                                if (isSelected) Color(0xFF388E3C) else MaterialTheme.colorScheme.onPrimary.copy(0.6f),
                                                if (isSelected) Color(0xFF388E3C) else Color.Gray.copy(alpha = 0.3f)
                                            )
                                        }

                                        Card(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .weight(1f)
                                                .clickable { priorityOption = option },
                                            colors = CardDefaults.cardColors(
                                                containerColor = backgroundColor
                                            ),
                                            border = BorderStroke(1.dp, borderColor),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = option,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = textColor
                                                )
                                            }
                                        }
                                    }
                                }

                            }
                        }

                        // Deadline Selection
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Deadline",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showDatePicker = true },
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
                                                text = "Date",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                            )
                                            Text(
                                                text = selectedDate.format(dateFormatter),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                        Icon(
                                            Icons.Default.CalendarToday,
                                            contentDescription = "Select Date",
                                            tint = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                                        )
                                    }
                                }
                            }
                        }

                        // Steps Section
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().imePadding(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Action Steps",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )

                                // Add step input
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Card(
                                        modifier = Modifier.weight(1f),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        elevation = CardDefaults.cardElevation(0.dp)
                                    ) {
                                        BasicTextField(
                                            value = stepText,
                                            onValueChange = { stepText = it },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                                color = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            singleLine = true,
                                            decorationBox = { innerTextField ->
                                                if (stepText.isEmpty()) {
                                                    Text(
                                                        text = "Add a step...",
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                                    )
                                                }
                                                innerTextField()
                                            },
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.onPrimary.copy(0.8f))
                                        )
                                    }

                                    FilledTonalButton(
                                        onClick = {
                                            if (stepText.isNotBlank()) {

                                                // add step to draft list
                                                goalScreenViewModel.addStepToDraft(title = stepText)

                                                // clear the text field
                                                stepText = ""
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        enabled = stepText.isNotBlank(),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary,
                                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Add Step",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }


                                // Steps list
                                if (draftSteps.isNotEmpty()) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        draftSteps.forEachIndexed { index, step ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                                elevation = CardDefaults.cardElevation(0.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .background(
                                                                MaterialTheme.colorScheme.primary,
                                                                CircleShape
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = step.stepOrder.toString(),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onPrimary,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }

                                                    Text(
                                                        text = step.title,
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        modifier = Modifier.weight(1f),
                                                        color = MaterialTheme.colorScheme.onPrimary
                                                    )

                                                    IconButton(
                                                        onClick = {
                                                            goalScreenViewModel.removeStepFromDraft(step.stepOrder)
                                                                  },
                                                        colors = IconButtonDefaults.iconButtonColors(
                                                            contentColor = Color.Red.copy(alpha = 0.7f)
                                                        )
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Delete,
                                                            contentDescription = "Delete Step",
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (draftSteps.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No steps added yet",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                            }
                        }

                        // Add bottom padding for navigation bar
                        item {
                            Spacer(
                                modifier = Modifier
//                                    .height(16.dp)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker){
        CustomDatePickerDialog(
            initialDate = selectedDate,
            onDateSelected = { selectedDate = it }
        ) {
            showDatePicker = false
        }
    }

}

@Composable
fun GoalDetailDialog(
    goalId: Int,
    viewModel: GoalScreenViewModel,
    onDismiss: () -> Unit,
    onGoalCompleted: () -> Unit,
    onGoalInComplete: () -> Unit,
    onUpdateClick: () -> Unit
) {

    LaunchedEffect(goalId) {
        viewModel.selectGoal(goalId)
    }

    val goalWithSteps by viewModel.selectedGoalWithSteps.collectAsState()


    if(goalWithSteps == null){
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent))
    }else{

    if(goalWithSteps!!.goal.id != goalId){
        Box(modifier = Modifier
            .size(5.dp)
            .background(color = Color.Transparent), )
    }
    else{

        val goal = goalWithSteps!!.goal
        val steps = goalWithSteps!!.steps
        val totalSteps = goalWithSteps!!.steps.size
        val completedSteps = goalWithSteps!!.steps.count { it.isCompleted }
            Log.d("Completed&Total", "in function: $completedSteps")

        // Create mutable state for editable fields
        var title by remember { mutableStateOf(goal.title) }
        var description by remember { mutableStateOf(goal.description) }
        var priority by remember { mutableStateOf(goal.priority) }
        var deadline by remember { mutableStateOf(convertDateString(goal.deadline)) }

        var animatedDismissState by remember { mutableStateOf(false) }

        var visibleInternal by remember { mutableStateOf(false) }
        var triggerDismiss by remember { mutableStateOf(false) }


        if(goal.isCompleted){
            onGoalCompleted()
        }

        LaunchedEffect(Unit) {
            visibleInternal = true
        }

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

        if(animatedDismissState){
            onGoalInComplete()
            visibleInternal = false
            triggerDismiss = true
        }

        LaunchedEffect(Unit) {
            visibleInternal = true
        }

        BackHandler {
            animatedDismissState = true
        }

        // Animation state
        var isVisible by remember { mutableStateOf(false) }

        val priorityAccentColor = when (priority.lowercase()) {
            "high" -> MaterialTheme.colorScheme.surfaceContainerLowest// Red accent
            "medium" -> MaterialTheme.colorScheme.surfaceContainerHigh // Orange accent
            else -> MaterialTheme.colorScheme.surfaceContainerHighest // Green accent

        }


        // Trigger animation when dialog opens
        LaunchedEffect(Unit) {
            isVisible = true
        }

        val targetProgress = if (totalSteps > 0) completedSteps.toFloat() / totalSteps else 0f

        // Animate progress from 0 to actual value
        val animatedProgress by animateFloatAsState(
            targetValue = if (isVisible) targetProgress else 0f,
            animationSpec = tween(
                durationMillis = 800,
                easing = FastOutSlowInEasing
            ),
            label = "progress_animation"
        )

        if (visibleInternal || triggerDismiss) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = overlayAlpha * 0.6f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = visibleInternal && !triggerDismiss
                ) {
                    animatedDismissState = true
                }
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
                    .align(Alignment.BottomCenter)
                    .offset(y = cardOffset)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {},
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                colors = CardDefaults.cardColors(
                        containerColor = priorityAccentColor
                    ),
    //            colors = CardDefaults.cardColors(containerColor = Color(0xFFEAEAEA)),
                elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
            ) {
                Column {
                     // Inject the composable content

                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Fixed Header Section

                        Column(
                            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 16.dp, top = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            // Goal title

                            Column (
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally) {


                                // edit Icon
                                Row(modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End) {
                                    IconButton(
                                        onClick = {
                                            // Set the selected habit for editing
                                            viewModel.setSelectedGoalForEditing(goalWithSteps!!)
                                            onUpdateClick.invoke()
                                            animatedDismissState = true

                                        },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "edit/done",
                                            tint = MaterialTheme.colorScheme.onSecondary,)
                                    }
                                }


                                // Title
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSecondary)

                                Spacer(modifier = Modifier.height(3.dp))

                                // Deadline
                                Text(
                                    text = if (deadline.isNotEmpty()) "Due: $deadline" else "No deadline",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondary.copy(0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Scrollable Content Section
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(bottom = 15.dp, start = 25.dp, end = 25.dp),
    //                        verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {

                            // Description section
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color.White.copy(alpha = 0.2f)
                                        ),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Description,
                                                    contentDescription = "Description",
                                                    tint = MaterialTheme.colorScheme.onSecondary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = "Description",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSecondary.copy(0.8f),
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text(
                                                text = description.ifEmpty { "No description provided" },
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                lineHeight = 20.sp)
                                        }
                                    }
                                }

                            // Progress indicator
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                ) {
                                    Canvas(
                                        modifier = Modifier
                                            .size(width = 160.dp, height = 100.dp)
                                            .align(Alignment.Center)
                                    ) {
                                        val strokeWidth = 17.dp.toPx()
                                        val radius = (size.width - strokeWidth) / 2
                                        val center = Offset(size.width / 2, size.height)

                                        // Background half circle
                                        drawArc(
                                            color = Color.White.copy(alpha = 0.2f),
                                            startAngle = 180f,
                                            sweepAngle = 180f,
                                            useCenter = false,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                            topLeft = Offset(center.x - radius, center.y - radius),
                                            size = Size(radius * 2, radius * 2)
                                        )

                                        // Animated progress arc
                                        if (animatedProgress > 0f) {
                                            drawArc(
                                                color = Color.White.copy(0.6f),
                                                startAngle = 180f,
                                                sweepAngle = animatedProgress * 180f,
                                                useCenter = false,
                                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                                topLeft = Offset(center.x - radius, center.y - radius),
                                                size = Size(radius * 2, radius * 2)
                                            )
                                        }
                                    }

                                    // Center label
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .offset(y = 10.dp),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.Bottom,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = completedSteps.toString(),
                                                style = MaterialTheme.typography.displayLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                fontFamily = FontFamily.Monospace
                                            )
                                            Text(
                                                text = "/ $totalSteps",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSecondary,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.offset(y = (-4).dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(30.dp))
                            }



                            // Steps timeline items
                            if (steps.isNotEmpty()) {
                                itemsIndexed(steps) { index, step ->
                                    val isVisible = remember { mutableStateOf(false) }

                                    LaunchedEffect(Unit) {
                                        delay(index * 100L)
                                        isVisible.value = true
                                    }

                                    TimelineStepItem(
                                        step = step,
                                        isFirst = index == 0,
                                        isLast = index == steps.size - 1,
                                        isVisible = isVisible.value,
                                        onToggle = { stepStatus ->
                                            viewModel.toggleStepCompletion(step)
                                            if(goal.isCompleted){
                                                onGoalCompleted()
                                            }else{
                                                Log.d("Completed&Total", "GoalDetailDialog: $completedSteps, $totalSteps")
                                                onGoalInComplete()
                                            }
                                                   },
                                    )
                                }
                            } else {
                                item {
                                    Text(
                                        text = "No steps added yet",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondary.copy(0.6f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp)
                                    )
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

@Composable
fun TimelineStepItem(
    step: Step,
    isFirst: Boolean,
    isLast: Boolean,
    isVisible: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val slideOffset by animateFloatAsState(
        targetValue = if (isVisible) 0f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "slide_animation"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "alpha_animation"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
        ,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Timeline line and dot
        Box(
            modifier = Modifier
                .width(30.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ){

            // Vertical line
            Column(modifier = Modifier.fillMaxHeight()) {

                if(isFirst && isLast){
                    Box(modifier = Modifier)
                }
                else if(isFirst){

                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .weight(0.5f)
                            .fillMaxHeight()
                            .background(color = Color.Transparent))

                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .weight(0.5f)
                            .fillMaxHeight()
                            .background(color = Color.Black.copy(alpha = 0.3f)))

                }else if(isLast){
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .weight(0.5f)
                            .fillMaxHeight()
                            .background(color = Color.Black.copy(alpha = 0.3f)))
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .weight(0.5f)
                            .fillMaxHeight()
                            .background(color = Color.Transparent))
                }
                else{
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(color = Color.Black.copy(alpha = 0.3f)))
                }
            }


            // Dot
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        color = Color.White,
                        shape = CircleShape
                    )
                    .clickable {
                        onToggle(!step.isCompleted)
                    },
                contentAlignment = Alignment.Center
            ) {
                    Icon(
                        imageVector = if (step.isCompleted) Icons.Default.Done else Icons.Default.Add,
                        contentDescription = "Completed",
                        tint = Color.Black,
                        modifier = Modifier.size(15.dp)
                    )

            }
        }

            // step description
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .graphicsLayer {
                        translationX = slideOffset * 200f
                        this.alpha = alpha
                    },
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier.padding(10.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
//                            if (step.isCompleted)
                            Color.White.copy(alpha = 0.2f)
//                        else
//                            Color.White.copy(alpha = 0.6f)
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,

                        ) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = if (step.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

}



