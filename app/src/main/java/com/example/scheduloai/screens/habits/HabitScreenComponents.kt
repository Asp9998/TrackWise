package com.example.scheduloai.screens.habits

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.scheduloai.R
import com.example.scheduloai.data.entity.Habit
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun HabitCard(
    habit: Habit,
    viewModel: HabitsScreenViewModel,
    currentDate: LocalDate,
    isToday: Boolean,
){

    val count by viewModel.getCountFor(habit.id, currentDate).collectAsState()


    LaunchedEffect(habit.id, currentDate) {
        viewModel.startTrackingCount(habit.id, currentDate)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp)
            .background(Color.Transparent, shape = RoundedCornerShape(20.dp))
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween

        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {

                Text(text = habit.icon,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.width(15.dp))

                Column {
                    // Title for habit
                    Text(
                        text = habit.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        color =  if(isToday) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                    )


                    // frequency
                    Text(
                        text = (if(habit.repeat == "Custom Days") habit.listOfCustomDay.toString().drop(1).dropLast(1) else habit.repeat)
//                                + " | $count/${habit.goalNumber} ${habit.goalUnit}"
                        ,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isToday) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                    )

                }
            }

            // Streak
            Row(
                modifier = Modifier
            ) {
                Text(
                    text = "" /* Streak comes here */,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold
                )

                if (isToday){
                    OnCompleteAnimation(
                        viewModel = viewModel,
                        habit = habit,
                        currentDate = currentDate,
                        count = count
                    )
                }
            }
        }
    }
}


@Composable
fun OnCompleteAnimation(
    viewModel: HabitsScreenViewModel,
    habit: Habit,
    currentDate: LocalDate,
    count: Int,
) {

    val isCompleted = count >= 1
    val coroutineScope = rememberCoroutineScope()
    var ringProgress by remember { mutableFloatStateOf(0f) }

    // Animation for the progress ring
    val animatedRingProgress by animateFloatAsState(
        targetValue = ringProgress,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )

    // Initialize ring progress
    LaunchedEffect(count) {
        ringProgress =
            count.toFloat() * 360f

    }

    LaunchedEffect(habit.id, currentDate) {
        viewModel.startTrackingCount(habit.id, currentDate)
    }


    // Handle plus button click
    fun onPlusClick() {
            coroutineScope.launch{
                viewModel.updateCount(
                    habitId = habit.id,
                    date = currentDate,
                    newCount = count + 1
                )
            }
    }

    Box(
        modifier = Modifier
            // Remove the vertical padding
            .size(45.dp),
        contentAlignment = Alignment.Center
    ) {
        // Background ring and progress ring

        val arcColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)

        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val strokeWidth = 6.dp.toPx()
            // Use the full available space for the ring
            val radius = (size.minDimension) / 2 - strokeWidth / 2
            val center = Offset(size.width / 2, size.height / 2)

            // Background circle
            drawCircle(
                color = Color.White.copy(alpha = 0.2f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )



            // Progress arc
            if (animatedRingProgress > 0) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = animatedRingProgress,
                    useCenter = false,
                    style = Stroke(
                        width = strokeWidth,
                        cap = StrokeCap.Round
                    ),
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2)
                )
            }
        }


        // Center button (Plus or Complete icon)
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(
                    color = Color.Transparent,
                    shape = CircleShape
                )
                .clickable(
                    enabled = !isCompleted,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }) {
                    if (!isCompleted) {
                        onPlusClick()
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(painter =
                if (isCompleted) {
                    painterResource(R.drawable.on_complete_icon)
                } else {
                    painterResource(R.drawable.add_bold_icon)
                       },
                contentDescription = "add / complete icon",
                tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp))
        }
    }
}


fun generateCalendarDays(): List<LocalDate> {
    val today = LocalDate.now()
    val startDate = today.minusDays(90)
    val endDate = today.plusDays(90)

    return (0..ChronoUnit.DAYS.between(startDate, endDate)).map {
        startDate.plusDays(it)
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailDialog(
    habit: Habit,
    date: LocalDate,
    viewModel: HabitsScreenViewModel,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit) {


    val coroutineScope = rememberCoroutineScope()
    val count by viewModel.getCountFor(habit.id, date).collectAsState()

    var ringProgress by remember { mutableFloatStateOf(0.5f) }

    // Simple animation for the progress ring
    val animatedRingProgress by animateFloatAsState(
        targetValue = ringProgress,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )

    // Check if habit is completed
    val isHabitCompleted = count >= 1

    // Initialize ring progress
    LaunchedEffect(count) {
        ringProgress = (count.toFloat() * 360f) + 0.5f
    }

    LaunchedEffect(habit.id, date) {
        viewModel.startTrackingCount(habit.id, date)
    }

    //     Handle plus button click
    fun onPlusClick() {
            coroutineScope.launch{
                viewModel.updateCount(
                    habitId = habit.id,
                    date = date,
                    newCount = count + 1
                )
            }
    }

    fun onMinusClick() {
        if (count > 0) {
            coroutineScope.launch {
                val range = viewModel.getHabitPeriodRange(habit, date)
                val maxCount = viewModel.getMaxCountInRange(habit.id, range)

                if (maxCount > 0) {

                    val newCount = (maxCount - 1).coerceAtLeast(0)
                    val targetDate = viewModel.getDateOfMaxCount(habit.id, range)
                    viewModel.updateCount(habitId = habit.id, date = targetDate, newCount = newCount)
                }
            }
        }
    }

    //     Handle complete button click
    fun onCompleteClick() {
        coroutineScope.launch {
            if(count <= 0){
                viewModel.updateCount(habitId = habit.id, date = date, newCount = 1)
            }
        }
    }


    fun onResetClick() {
        coroutineScope.launch {
            val range = viewModel.getHabitPeriodRange(habit, date)
            range.forEach { dateInRange ->
                viewModel.updateCountSilently(habit.id, dateInRange, 0)
            }
            viewModel.refreshCurrentDay(date) // <- Only refresh current screen's date
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier,
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                ),
            ) {
                Column(
                    modifier = Modifier
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // update habit Icon
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = {
                                // Set the selected habit for editing
                                viewModel.setSelectedHabitForEditing(habit)
                                onDismiss.invoke()
                                onEditClick.invoke()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "edit/done",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    // Icon and Title in one row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = habit.icon,
                            style = MaterialTheme.typography.titleLarge)

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = habit.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Frequency
                    Text(
                        text = (if (habit.repeat == "Custom Days") habit.listOfCustomDay.toString().drop(1).dropLast(1)
                        else habit.repeat)
//                                + " | $count/${habit.goalNumber} ${habit.goalUnit} "
                        ,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(0.6f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Progress Ring with Plus/Minus buttons
                    Box(
                        modifier = Modifier.size(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Background ring and progress

                        val arcBackground = MaterialTheme.colorScheme.surfaceContainerLow

//                        Canvas(
//                            modifier = Modifier.fillMaxSize()
//                        ) {
//                            val strokeWidth = 20.dp.toPx()
//                            val radius = (size.minDimension - strokeWidth) / 2
//                            val center = Offset(size.width / 2, size.height / 2)
//
//                            drawCircle(
//                                color = arcBackground,
//                                radius = radius,
//                                center = center,
//                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
//                            )
//
//                            // Progress arc
//                            if (animatedRingProgress > 0) {
////                                drawArc(
////                                    color = Color(0xFF20C78E),
////                                    startAngle = -90f,
////                                    sweepAngle = animatedRingProgress,
////                                    useCenter = false,
////                                    style = Stroke(
////                                        width = strokeWidth,
////                                        cap = StrokeCap.Round
////                                    ),
////                                    topLeft = Offset(center.x - radius, center.y - radius),
////                                    size = Size(radius * 2, radius * 2)
////                                )
//
////                                val maxQuarter = 90f
////                                val currentSweep = if (animatedRingProgress < maxQuarter) {
////                                    animatedRingProgress   // grow from 0 to 90°
////                                } else {
////                                    maxQuarter             // fixed at 90° after first quarter
////                                }
////
////                                drawArc(
////                                    brush = Brush.linearGradient(
////                                        colors = listOf(Color(0xFF20C78E), Color(0xFF1B4434))
////                                    ),
////                                    startAngle = -90f + animatedRingProgress,  // moves along progress
////                                    sweepAngle = currentSweep,                // gradually grows
////                                    useCenter = false,
////                                    style = Stroke(
////                                        width = strokeWidth,
////                                        cap = StrokeCap.Round
////                                    ),
////                                    topLeft = Offset(center.x - radius, center.y - radius),
////                                    size = Size(radius * 2, radius * 2)
////                                )
//
//                                val maxQuarter = 90f
//                                val wrappedProgress = animatedRingProgress.coerceAtMost(360f - maxQuarter)
//
//                                // stop start before 360
//
//                                // gradually grow at start
//                                val currentSweep =
//                                    if (wrappedProgress < maxQuarter) {
//                                    wrappedProgress
//                                } else {
//                                    maxQuarter
//                                }
//
//                                drawArc(
//                                    brush = Brush.linearGradient(
//                                        colors = listOf(Color(0xFF20C78E), Color(0xFF1B4434))
//                                    ),
//                                    startAngle = -90f + wrappedProgress,  // moves along progress
//                                    sweepAngle = currentSweep,            // quarter arc
//                                    useCenter = false,
//                                    style = Stroke(
//                                        width = strokeWidth,
//                                        cap = StrokeCap.Round
//                                    ),
//                                    topLeft = Offset(center.x - radius, center.y - radius),
//                                    size = Size(radius * 2, radius * 2)
//                                )
//
//
//
//                            }
//                        }

                        Canvas(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            val strokeWidth = 20.dp.toPx()
                            val radius = (size.minDimension - strokeWidth) / 2
                            val center = Offset(size.width / 2, size.height / 2)

                            // Background circle
                            drawCircle(
                                color = arcBackground,
                                radius = radius,
                                center = center,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )

                            if (animatedRingProgress > 0) {
                                val maxQuarter = 180f

                                // Number of full rotations (360°) completed
                                val completedLoops = (animatedRingProgress / 360f).toInt()

                                // Progress inside current rotation
                                val wrappedProgress =(animatedRingProgress % 360f)

                                // Sweep grows from 0 → 90
                                val currentSweep = if (wrappedProgress < maxQuarter) {
                                    wrappedProgress
                                } else {
                                    maxQuarter
                                }

                                // Adjusted start angle:
                                // we shift by (wrappedProgress - currentSweep) so arc always ends at wrappedProgress
                                val adjustedStart = -90f + wrappedProgress - currentSweep

                                // Draw completed loops (each exactly 90° arc)
//                                for (i in 0 until completedLoops) {
////                                    drawArc(
////                                        brush = Brush.linearGradient(
////                                            colors = listOf(Color(0xFF20C78E), Color(0xFF1B4434))
////                                        ),
////                                        startAngle = -90f + (i * 360f),
////                                        sweepAngle = maxQuarter,
////                                        useCenter = false,
////                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
////                                        topLeft = Offset(center.x - radius, center.y - radius),
////                                        size = Size(radius * 2, radius * 2)
////                                    )
//                                }

                                // Draw the ongoing arc (never exceeds circle size)
                                drawArc(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFF29FFB3), Color(0xFF348364),
                                            arcBackground, arcBackground)
                                    ),
                                    startAngle = adjustedStart,
                                    sweepAngle = currentSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    topLeft = Offset(center.x - radius, center.y - radius),
                                    size = Size(radius * 2, radius * 2)
                                )
                            }
                        }


                        // Count display in center
                        Text(
                            text = count.toString(),
//                            style = MaterialTheme.typography.headlineLarge,
                            fontSize = 55.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )

                        // Minus button (left)
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset(x = (-20).dp)
                        ) {
                            FloatingActionButton(
                                onClick = { onMinusClick() },
                                modifier = Modifier.size(48.dp),
                                containerColor = Color(0xFFEF4444),
//                                containerColor = Color(0xFFFF4C4C),
                                contentColor = Color.White
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease count"
                                )
                            }
                        }

                        // Plus button (right)
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = 20.dp)
                        ) {
                            FloatingActionButton(
                                onClick = { onPlusClick() },
                                modifier = Modifier.size(48.dp),
                                containerColor = Color(0xFF10B981),
//                                containerColor = Color(0xFF047857),
                                contentColor = Color.White
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase count"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Bottom action row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                        horizontalArrangement = if(!isHabitCompleted) Arrangement.spacedBy(16.dp) else Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // Toggle between Complete habit button and Reset button
                        if (isHabitCompleted) {

                            // Reset button when habit is completed
                            IconButton(
                                onClick = { onResetClick() },
                                modifier = Modifier
                                    .background(
                                        Color(0xFFFF6B35),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .size(48.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.previous_icon),
                                    contentDescription = "Reset",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            // Complete habit button when habit is not completed
                            Button(
                                onClick = { onCompleteClick() },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF6366F1)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {

                                    Text(
                                        text = "Complete",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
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
