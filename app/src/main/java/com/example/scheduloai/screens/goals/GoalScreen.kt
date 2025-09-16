package com.example.scheduloai.screens.goals

import ConfettiAnimation
import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.scheduloai.R
import com.example.scheduloai.components.BottomNavigationBar
import com.example.scheduloai.components.CustomDatePickerDialog
import com.example.scheduloai.components.DelayedEmptyShowBody
import com.example.scheduloai.components.TopAppBar
import com.example.scheduloai.data.entity.Goal
import com.example.scheduloai.model.goalModel.GoalWithSteps
import com.example.scheduloai.data.entity.Step
import com.example.scheduloai.data.entity.Reminder
import com.example.scheduloai.model.reminder.ReminderType
import com.example.scheduloai.navigation.Screen
import com.example.scheduloai.reminderWorkSpace.ReminderViewModel
import com.example.scheduloai.ui.theme.exo2
import com.example.scheduloai.utils.convertDateString
import com.example.scheduloai.utils.toLocalDate
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter


val LocalSelectedGoalId = compositionLocalOf<String?> { null }

@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun GoalScreen(navController: NavController,
               goalScreenViewModel: GoalScreenViewModel = hiltViewModel(),
               reminderViewModel: ReminderViewModel = hiltViewModel()
){

    var showAddGoalTemplate by remember { mutableStateOf(false) }
    var showUpdateGoalOverlay by remember { mutableStateOf(false) }
    var showGoalDetailOverlay by remember {mutableStateOf(false)}
    var showConfetti by remember { mutableStateOf(false) }


    val goalList by goalScreenViewModel.allGoalsWithSteps.collectAsState()

    var goalId by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                screenLabel = Screen.Goals.title,
                isActionIcon = true
            ) {
                showAddGoalTemplate = true
            }
        },
        bottomBar = {
            BottomNavigationBar(navController = navController)
        },
        containerColor = Color.Transparent // Optional: match your design
    ) { paddingValues ->
        // Main content area (between topBar and bottomBar)
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = Color.Transparent
        ) {



            if (goalList.isEmpty()) {
                Column(modifier = Modifier.fillMaxSize(),
                    horizontalAlignment =Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Spacer(modifier = Modifier.height(77.dp))
                    DelayedEmptyShowBody(
                        image = painterResource(R.drawable.goal_icon),
                        screenTitle = "There are no goals yet...",
                        buttonLabel = "Create New Goal"
                    ) {
                        showAddGoalTemplate = true
                    }
                }
            } else {
                MainContent(
                    goalScreenViewModel = goalScreenViewModel,
                    reminderViewModel = reminderViewModel,
                    goalList = goalList,
                    onGoalDetailsClick = {
                        goalId = it
                        showGoalDetailOverlay = true
                    }
                )
            }
        }
    }

    if(showGoalDetailOverlay){
        GoalDetailDialog(
            goalId = goalId,
            viewModel = goalScreenViewModel,
            onGoalCompleted = {showConfetti = true},
            onGoalInComplete = {showConfetti = false},
            onDismiss = { showGoalDetailOverlay = false}
        ) {
            showUpdateGoalOverlay = true
        }
    }


    if (showAddGoalTemplate) {
        AddGoalOverlay(
            goalScreenViewModel = goalScreenViewModel,
            reminderViewModel = reminderViewModel,
            onDismiss = { showAddGoalTemplate = false },
        )
    }
    if(showUpdateGoalOverlay){
        UpdateGoalOverlay(
            onDismiss = {showUpdateGoalOverlay = false},
            goalScreenViewModel = goalScreenViewModel,
        )
    }

    ConfettiAnimation(
        isVisible = showConfetti,
        modifier = Modifier
            .fillMaxSize()
            .zIndex(1f)
    )

    Log.d("TrueOrFalse", "GoalScreen: $showConfetti")

}


@RequiresApi(Build.VERSION_CODES.S)
@Composable
fun MainContent(
    goalScreenViewModel: GoalScreenViewModel,
    reminderViewModel: ReminderViewModel,
    goalList: List<GoalWithSteps>,
    onGoalDetailsClick: (goalID: Int) -> Unit
) {


    // Keep track of which goals have their delete buttons showing
    val showDeleteMap = remember { mutableStateMapOf<String, Boolean>() }

     Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, start = 16.dp, end = 16.dp)
        ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        items(
                            items = goalList,
                            key = { it.goal.id } // Use the goal's ID as the key for stable identity
                        ) { goalList ->

                            var reminder by remember {  mutableStateOf<Reminder>(Reminder(id = 0, type = ReminderType.HABIT, title = "")) }

                            LaunchedEffect(goalList.goal.id) {
                                reminder = reminderViewModel.getReminderByIdAndType(
                                    id = goalList.goal.id,
                                    type = ReminderType.GOAL
                                )
                            }
                            SwipeableGoalCard(
                                goalWithSteps = goalList,
                                showDelete = showDeleteMap[goalList.goal.id.toString()] == true,
                                onDeleteStateChange = { isShowing ->
                                    showDeleteMap[goalList.goal.id.toString()] = isShowing
                                },
                                onDelete = {
                                    // Remove the goal from the map before removing it from the list
                                    showDeleteMap.remove(goalList.goal.id.toString())

                                    // remove the goal from the list
                                    goalScreenViewModel.deleteGoal(goalList.goal)

                                    // remove reminder
                                    reminderViewModel.deleteReminder(reminder)
                                },
                                onCardClick = {
                                    onGoalDetailsClick(goalList.goal.id)
                                }
                            )
                        }

                        // Top padding
                        item {
                            Spacer(modifier = Modifier.height(5.dp))
                        }
                    }
            }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SwipeableGoalCard(
    goalWithSteps: GoalWithSteps,
    showDelete: Boolean,
    onDeleteStateChange: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onCardClick: () -> Unit
) {
    // Get the currently selected goal ID from the parent
    val selectedGoalId = remember { mutableStateOf<String?>(null) }.apply {
        this.value = LocalSelectedGoalId.current
    }

    // Determine if this card is selected
    val isSelected = selectedGoalId.value == goalWithSteps.goal.id.toString()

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

    var showDeleteDialog by remember { mutableStateOf(false) }


    Box(
        modifier = Modifier
            .fillMaxWidth()
//            .border(2.dp, Color.White)
            .padding(horizontal = 6.dp, vertical = 8.dp)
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
                    .size(48.dp)
                    .background(Color(0xFFB3261E), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Goal",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        val interactionSource = remember { MutableInteractionSource() }

        // The actual goal card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = offsetX)
                .graphicsLayer {
                    // Apply a single consistent fade effect to the entire card
                    alpha = cardAlpha
                }
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = null,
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
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            GoalCardContent(
                goalWithSteps = goalWithSteps,
                buttonsEnabled = !showDelete
            )
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false
                onDeleteStateChange(false)
                               },
            title = { Text( text = "Delete Goal",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Medium)
            },
            text = { Text(text =
                "Are you sure you want to delete this Goal?\n\n" +
                        "All progress and history related to this Goal will also be permanently deleted.",
                color = MaterialTheme.colorScheme.onPrimary.copy(0.6f),

                ) },
            confirmButton = {
                TextButton(onClick = {
                    onDelete.invoke()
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



@Composable
fun GoalCardContent(goalWithSteps: GoalWithSteps,
                    buttonsEnabled: Boolean = true){

    val goal = goalWithSteps.goal
    val totalSteps = goalWithSteps.steps.size
    val completedSteps = goalWithSteps.steps.count { it.isCompleted }

    // Calculate progress based on completed steps
         val progressPercentage = if (totalSteps > 0) {
            ((completedSteps.toFloat() / totalSteps) * 100).toInt()
        } else 0

    // Get priority color based on the priority string
    val priorityColor = when (goal.priority) {
        "High" -> Color(0xFFFF5722) // More vibrant red
        "Medium" -> Color(0xFFFF9800) // Vibrant orange
        else -> Color(0xFF4CAF50) // Vibrant green
    }

    // Card with elevation and rounded corners
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header section with title and progress
            Column {

                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = exo2,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = goal.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Normal,
                    lineHeight = 20.sp,
                    modifier = Modifier.alpha(0.8f)
                )


                // Celebration message with enhanced styling
                AnimatedVisibility(
//                    visible = completedSteps >= totalSteps && totalSteps > 0,
                    visible = goalWithSteps.goal.isCompleted,
                    enter = fadeIn() + expandVertically() + scaleIn(),
                    exit = fadeOut() + shrinkVertically() + scaleOut()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.inverseSurface
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "🎉",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Goal Completed!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Priority and Deadline with cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Priority card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Priority",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            color = priorityColor,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = goal.priority,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = priorityColor
                                )
                            }
                        }
                    }

                    // Deadline card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = "Deadline",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = convertDateString(goal.deadline),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Steps section with modern header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step Completed",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary.copy(0.8f)
                    )

                    Text(
                        text = "$completedSteps of $totalSteps",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(0.4f),
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom step progress indicator
                CustomStepProgressIndicator(
                    totalSteps = totalSteps,
                    completedSteps = completedSteps,
                    progressPercentage = progressPercentage
                )

                Spacer(modifier = Modifier.height(16.dp))

            }

            // Disabled overlay with better visual feedback
            if (!buttonsEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Color.Black.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable(enabled = false) { }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateGoalOverlay(
    onDismiss: () -> Unit,
    goalScreenViewModel: GoalScreenViewModel,
) {

    var visibleInternal by remember { mutableStateOf(false) }
    var triggerDismiss by remember { mutableStateOf(false) }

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
        goalScreenViewModel.resetDraftSteps()
    }

    // Reset form when overlay becomes invisible
    LaunchedEffect(Unit) {
        visibleInternal = true
    }


    BackHandler {
        animateDismiss() // This will close the overlay instead of exiting the app
    }


    val selectedGoal by goalScreenViewModel.selectedGoal.collectAsState()

    // Dismiss if null
    if (selectedGoal == null) {
        LaunchedEffect(Unit) {
            animateDismiss()
        }
        return
    }

    val goal = selectedGoal!!.goal
    val initialSteps = selectedGoal!!.steps

// Now use these to safely initialize states
    var uuid = goal.id
    var title by remember { mutableStateOf(goal.title) }
    var description by remember { mutableStateOf(goal.description) }
    var priorityOption by remember { mutableStateOf(goal.priority) }
    var selectedDate by remember { mutableStateOf(goal.deadline.toLocalDate()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var stepText by remember { mutableStateOf("") }
    val steps = remember { mutableStateListOf<Step>().apply { addAll(initialSteps) } }

    LaunchedEffect(Unit) {
        steps.forEach { steps ->
            goalScreenViewModel.addStepToDraft(steps.title)
        }
    }



    val keyboardController = LocalSoftwareKeyboardController.current

    val draftSteps by goalScreenViewModel.draftSteps.collectAsState()

    val priorityOptions = listOf("Low", "Medium", "High")
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

//     Validation
    val isValidForm = title.isNotBlank() && description.isNotBlank()

    if (visibleInternal || triggerDismiss) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = overlayAlpha * 0.6f))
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
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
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
                                text = "Update Goal",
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
                                            animateDismiss()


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
                                        keyboardActions = KeyboardActions.Default,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences,
                                            imeAction = ImeAction.Done
                                        ),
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
                                        maxLines = 4,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences,
                                            imeAction = ImeAction.Done
                                        ),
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
                                            tint = MaterialTheme.colorScheme.primary.copy(0.6f)
                                        )
                                    }
                                }
                            }
                        }

                        // Steps Section
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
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
                                                        color = MaterialTheme.colorScheme.onPrimary.copy(0.6f)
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
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.weight(1f)
                                                    )

                                                    IconButton(
                                                        onClick = {
                                                            goalScreenViewModel.removeStepFromDraft(
                                                                step.stepOrder
                                                            )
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
                                    .height(16.dp)
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                            )
                        }
                    }
                }
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        CustomDatePickerDialog(initialDate = selectedDate,
            onDateSelected = {selectedDate = it}
        ) {
            showDatePicker = false
        }
    }
}



