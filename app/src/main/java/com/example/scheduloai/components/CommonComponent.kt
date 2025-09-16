package com.example.scheduloai.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign


@Composable
fun HorizontalDrawer(
    onDismiss: () -> Unit = {},
    content: @Composable ColumnScope.(dismiss:()-> Unit) -> Unit
) {

    var animatedDismissState by remember { mutableStateOf(false) }

    var visibleInternal by remember { mutableStateOf(false) }
    var triggerDismiss by remember { mutableStateOf(false) }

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
            visibleInternal = false
            triggerDismiss = true

    }

    LaunchedEffect(Unit) {
        visibleInternal = true
    }

    val dismiss: () -> Unit = { animatedDismissState = true }

    BackHandler {
        animatedDismissState = true
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = overlayAlpha * 0.2f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = visibleInternal && !triggerDismiss
            ) { animatedDismissState = true }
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
                ) {},
            shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp)
        ) {
            Column {
                content(dismiss) // Inject the composable content
            }
        }
    }
}


@Composable
fun DelayedEmptyShowBody(
    image: Painter,
    screenTitle: String,
    buttonLabel: String,
    onCreateClick: () -> Unit
) {
    var showContent by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(50) // 10 milliseconds delay
        showContent = true
    }

    if (showContent) {
        EmptyShowBody(
            image = image,
            screenTitle = screenTitle,
            buttonLabel = buttonLabel,
            onCreateClick = {onCreateClick.invoke()}
        )
    }
}


//@Composable
//fun EmptyShowBody(image: Painter,
//                  screenTitle: String,
//                  buttonLabel: String,
//                  onCreateClick: () -> Unit
//
//){
//
//    Column(modifier = Modifier,
//        horizontalAlignment =Alignment.CenterHorizontally,
//        verticalArrangement = Arrangement.Center
//    ) {
//
//        // Image
//        Image(painter = image,
//            contentDescription = null,
//            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.4f)),
//            modifier = Modifier
//                .size(100.dp)
//        )
//
//        Spacer(modifier = Modifier.height(20.dp))
//
//        // Text
//        Text(text = screenTitle,
//            fontWeight = FontWeight.SemiBold,
//            style = MaterialTheme.typography.titleMedium,
//            color = MaterialTheme.colorScheme.onPrimary.copy(0.4f)
//        )
//
//        Spacer(modifier = Modifier.height(12.dp))
//
//        // Button
//        Card(modifier = Modifier
//            .padding(5.dp)
//            .clickable(
//                onClick = {
//                    onCreateClick.invoke()
//                }
//            ),
//            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary
//            )) {
//            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
//                Icon(imageVector = Icons.Default.Add,
//                    contentDescription = null,
//                    tint = Color.White,
//                    modifier = Modifier.size(25.dp))
//                Text(text = buttonLabel,
//                    fontSize = 19.sp, color = Color.White,
//                    fontWeight = FontWeight.Medium)
//
//
//            }
//        }
//
//
//
//    }
//
//}

@Composable
fun EmptyShowBody(
    image: Painter,
    screenTitle: String,
    buttonLabel: String,
    onCreateClick: () -> Unit
) {
    // Animation states
    var visible by remember { mutableStateOf(false) }
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    // Entrance animations
    val slideUpAnimation by animateDpAsState(
        targetValue = if (visible) 0.dp else 100.dp,
        animationSpec = tween(
            durationMillis = 800,
            easing = FastOutSlowInEasing
        ),
        label = "slideUp"
    )

    val fadeInAnimation by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "fadeIn"
    )

    // Pulse animation for the image
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Floating animation for the image
    val floatingOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floating"
    )

    // Button hover state
    var isButtonPressed by remember { mutableStateOf(false) }
    val buttonScale by animateFloatAsState(
        targetValue = if (isButtonPressed) 0.95f else 1f,
        animationSpec = tween(150),
        label = "buttonScale"
    )

    // Trigger entrance animation
    LaunchedEffect(Unit) {
        delay(50) // Small delay for better effect
        visible = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationY = slideUpAnimation.toPx()
                alpha = fadeInAnimation
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        // Animated Image with floating effect
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                    translationY = floatingOffset
                }
        ) {
            Image(
                painter = image,
                contentDescription = null,
                colorFilter = ColorFilter.tint(
                    MaterialTheme.colorScheme.onPrimary.copy(0.3f)
                ),
                modifier = Modifier
                    .size(120.dp)

            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Animated Text with typewriter effect
        AnimatedText(
            text = screenTitle,
            visible = visible,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Modern Animated Button
        Card(
            modifier = Modifier
                .padding(8.dp)
                .graphicsLayer {
                    scaleX = buttonScale
                    scaleY = buttonScale
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            isButtonPressed = true
                            tryAwaitRelease()
                            isButtonPressed = false
                        }
                    ) {
                        onCreateClick()
                    }
                },
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp,
                pressedElevation = 4.dp
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Animated Icon
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(24.dp)
                        .graphicsLayer {
                            rotationZ = if (isButtonPressed) 180f else 0f
                        }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = buttonLabel,
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun AnimatedText(
    text: String,
    visible: Boolean,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    var displayedText by remember { mutableStateOf("") }

    LaunchedEffect(visible) {
        if (visible) {
            displayedText = ""
            text.forEachIndexed { index, _ ->
                delay(50) // Typewriter delay
                displayedText = text.substring(0, index + 1)
            }
        }
    }

    Text(
        text = displayedText,
        style = style,
        modifier = modifier,
        textAlign = TextAlign.Center
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaterialTimePickerDialog(
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
    initialHour: Int = 12,
    initialMinute: Int = 0,
    is24Hour: Boolean = false,

    // Custom color parameters
    containerColor: Color = MaterialTheme.colorScheme.surface,
    clockDialColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    clockDialSelectedContentColor: Color = MaterialTheme.colorScheme.onSecondary,
    clockDialUnselectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,
    selectorColor: Color = MaterialTheme.colorScheme.primary,
    periodSelectorBorderColor: Color = MaterialTheme.colorScheme.outline,

    periodSelectorSelectedContainerColor: Color = MaterialTheme.colorScheme.primary.copy(0.6f),
    periodSelectorUnselectedContainerColor: Color = Color.Transparent,

    periodSelectorSelectedContentColor: Color = MaterialTheme.colorScheme.onSecondary,
    periodSelectorUnselectedContentColor: Color = MaterialTheme.colorScheme.onPrimary,

    timeSelectorSelectedContainerColor: Color = MaterialTheme.colorScheme.primary.copy(0.6f),
    timeSelectorUnselectedContainerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    timeSelectorSelectedContentColor: Color = MaterialTheme.colorScheme.onSecondary,
    timeSelectorUnselectedContentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = is24Hour
    )

    // Use Dialog instead of AlertDialog for better control over sizing
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false // This allows the dialog to use more screen width
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f) // Use 90% of screen width
                .wrapContentHeight()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Text(
                    text = "Select Time",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                // Custom themed TimePicker
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurface
                ) {
                    TimePicker(
                        state = timePickerState,
                        modifier = Modifier.fillMaxWidth(),
                        colors = TimePickerDefaults.colors(
                            clockDialColor = clockDialColor,
                            clockDialSelectedContentColor = clockDialSelectedContentColor,
                            clockDialUnselectedContentColor = clockDialUnselectedContentColor,
                            selectorColor = selectorColor,
                            containerColor = containerColor,
                            periodSelectorBorderColor = periodSelectorBorderColor,
                            periodSelectorSelectedContainerColor = periodSelectorSelectedContainerColor,
                            periodSelectorUnselectedContainerColor = periodSelectorUnselectedContainerColor,
                            periodSelectorSelectedContentColor = periodSelectorSelectedContentColor,
                            periodSelectorUnselectedContentColor = periodSelectorUnselectedContentColor,
                            timeSelectorSelectedContainerColor = timeSelectorSelectedContainerColor,
                            timeSelectorUnselectedContainerColor = timeSelectorUnselectedContainerColor,
                            timeSelectorSelectedContentColor = timeSelectorSelectedContentColor,
                            timeSelectorUnselectedContentColor = timeSelectorUnselectedContentColor,
                        )
                    )
                }

                // Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    TextButton(
                        onClick = {
                            onTimeSelected(timePickerState.hour, timePickerState.minute)
                            onDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDatePickerDialog(
    initialDate: LocalDate = LocalDate.now(),
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    // Convert LocalDate to milliseconds for Material 3 DatePicker
    val initialDateMillis = initialDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDateMillis,
        initialDisplayMode = DisplayMode.Picker // Force to calendar picker mode only
    )

    DatePickerDialog(
        colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                     datePickerState.selectedDateMillis?.let { millis ->
                         // Convert back using UTC to avoid timezone shifts
                         val selectedDate = Instant.ofEpochMilli(millis)
                             .atZone(ZoneOffset.UTC)
                             .toLocalDate()
                         onDateSelected(selectedDate)
                         onDismiss.invoke()
                     }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            showModeToggle = false,
            modifier = Modifier.fillMaxWidth(),
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}


