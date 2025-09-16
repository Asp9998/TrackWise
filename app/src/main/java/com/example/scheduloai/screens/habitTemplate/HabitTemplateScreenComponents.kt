package com.example.scheduloai.screens.habitTemplate

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scheduloai.R
import com.example.scheduloai.model.habitModel.HabitDetails
import com.example.scheduloai.utils.CustomToggleButton
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CreateCustomHabit(onAddHabitClick: (habit: HabitDetails) -> Unit) {

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Transparent),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .clickable {
                        onAddHabitClick.invoke(
                            HabitDetails(
                            title = "Enter habit name...",
                            emoji = "✅",
                            description = "",
                            goalNumber = 1,
                            goalUnit = "Count")
                        )
                    }
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left side: Emoji + Habit name
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painter = painterResource(R.drawable.done_icon),
                        tint = Color.Blue,
                        contentDescription = "custom habit icon",
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "Create a Custom Habit",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                // Right side: Arrow
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "View Habit",
                    tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
fun CardForEachHabit(
    habit: HabitDetails,
    onAddHabitClick: (habit: HabitDetails) -> Unit
) {

    Row(
        modifier = Modifier
            .clickable {
                onAddHabitClick.invoke(habit)
            }
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left side: Emoji + Habit name
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = habit.emoji, // You can customize this emoji per habit if needed
                modifier = Modifier.padding(end = 8.dp),
                fontSize = 20.sp
            )
            Text(
                text = habit.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }

        // Right side: Arrow
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "View Habit",
            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
        )
    }
}



@Composable
fun CardTitleAndEmoji(
    title: String,
    emoji: String,
    editState: MutableState<Boolean>,
    onTitleChange: (newTitle: String, previousTitle: String) -> Unit,
    onEditClick: () -> Unit
) {

    var titleText by remember { mutableStateOf(title) }

    // These hold the placeholder value at the moment user enters edit mode
    var titlePlaceholder by remember { mutableStateOf(title) }
//    var descriptionPlaceholder by remember { mutableStateOf(description) }

    // Update local text + placeholder when edit mode starts
    LaunchedEffect(editState.value) {
        if (editState.value) {
            titlePlaceholder = title
            titleText = ""
        } else {
            titleText = title
        }
    }

    Box(modifier = Modifier.fillMaxWidth()){

        // icon
        Text(text = emoji,
            fontSize = 32.sp,
            modifier = Modifier.align(Alignment.Center)
        )

        // edit button
        IconButton(
            modifier = Modifier.align(Alignment.CenterEnd),
            onClick = {
                onEditClick.invoke()
            },
        ) {
            Icon(
                imageVector = if(editState.value) Icons.Default.Done else Icons.Default.Edit,
                contentDescription = "edit/done",
                tint = MaterialTheme.colorScheme.onPrimary,

            )
        }

    }

    Spacer(modifier = Modifier.height(8.dp))

    // TITLE
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (editState.value) {
            BasicTextField(
                value = titleText,
                onValueChange = {
                    titleText = it
                    onTitleChange(it.trim(), titlePlaceholder)
                                },
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)),
                decorationBox = { innerTextField ->
                    if (titleText.isEmpty() == true) {
                        Text(
                            text = title,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(8.dp)
            )
        } else {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,

            )
        }
    }
}




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrequencySelector(
    selectedFrequency: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit ={},
    onFrequencyChange: (String) -> Unit ={},
    frequencyOptions: List<String>
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { onExpandedChange(!expanded) },
    ) {

        Row(modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){

            Text(text = "Repeat",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimary,
            )

            Card(
                modifier = Modifier
                    .width(120.dp)
                    .height(40.dp)
                    .menuAnchor()
                    .clickable {
                        onExpandedChange(!expanded)
                    }
                    .clip(RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxSize().clip(RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = selectedFrequency,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }

                ExposedDropdownMenu(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    expanded = expanded,
                    onDismissRequest = { onExpandedChange(false) },
                    modifier = Modifier.width(120.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    frequencyOptions.forEachIndexed { index, option ->
                        DropdownMenuItem(
                            text = { Text(text = option, color = MaterialTheme.colorScheme.onPrimary) },
                            onClick = {
                                onFrequencyChange(option)
                                onExpandedChange(false)
                            },

                        )
                        if(index != frequencyOptions.size - 1){
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CustomDaysSelector(fullDayNames: List<String>,
                       selectedDays: Set<String>,
                       onSelectDays: (Set<String>) -> Unit) {
    Spacer(modifier = Modifier.height(12.dp))

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {

        items(fullDayNames) { day ->
            val isSelected = selectedDays.contains(day)

            Surface(
                modifier = Modifier
                    .height(36.dp)
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        onSelectDays(
                            if (isSelected) selectedDays - day
                            else selectedDays + day
                        )
                    },
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = day,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

}

@Composable
fun StartOnDate(startDate: LocalDate,
                dateFormatter: DateTimeFormatter,
                showStartDatePicker: (Boolean) -> Unit) {
    // start row
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text( text = "Start On",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimary,
            )

        Card(
            modifier = Modifier
                .width(120.dp)
                .height(40.dp)
                .clickable { showStartDatePicker(true) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
            shape = RoundedCornerShape(8.dp),
        ) {
            Row(modifier = Modifier.fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = startDate.format(dateFormatter),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp).fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ReminderSelection(reminderTime: String, showTimePicker: (Boolean) -> Unit) {

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text( text = "Reminder Time",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimary,
        )

        Card(
            modifier = Modifier
                .width(120.dp)
                .height(40.dp)
                .clickable { showTimePicker(true) },
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
            shape = RoundedCornerShape(8.dp),
        ) {
            Row(modifier = Modifier.fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = reminderTime,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp).fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
fun EndOnDate(
    isEndDateEnabled: Boolean = false,
    dateFormatter: DateTimeFormatter,
    endDate: LocalDate?,
    onEndDateSelect: (Boolean) -> Unit,
    onEndDateDisable: () -> Unit
) {

    var isEndDateEnabled by remember { mutableStateOf(isEndDateEnabled) }

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("End On",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimary,
        )

        CustomToggleButton(
            checked = isEndDateEnabled,
            onCheckedChange = {
                isEndDateEnabled = !isEndDateEnabled
                if(!isEndDateEnabled){
                    onEndDateDisable.invoke()
                }
            },
            width = 48.dp,
            height = 28.dp,
            thumbSize = 20.dp
        )
    }

    if (isEndDateEnabled) {

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Valid Until",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimary,
            )

            Card(
                modifier = Modifier
                    .width(120.dp)
                    .height(40.dp)
                    .clickable { onEndDateSelect(true) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                shape = RoundedCornerShape(8.dp),
            ) {
                Row(modifier = Modifier.fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically){
                    Text(
                        text = endDate?.format(dateFormatter) ?: "Select date",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}


@Composable
fun ColorSelection(habitColors: List<Long>,
                   onSelect: (Long) -> Unit) {

    var selectedColorIndex by remember { mutableIntStateOf(0) }

    Text(
        text = "Color Theme",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Start,
        color = MaterialTheme.colorScheme.onPrimary,
    )
    Spacer(modifier = Modifier.height(4.dp))

    FlowRow(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.Center

    ) {
        habitColors.forEachIndexed { index, color ->
            val isSelected = selectedColorIndex == index
            Box(
                modifier = Modifier
                    .size(50.dp).padding(3.dp)
                    .background(
                        color = Color(color).copy(alpha = 0.8f),
                        shape = CircleShape
                    )
                    .clip(CircleShape)
                    .clickable {
                        selectedColorIndex = index
                        onSelect(color)
                    }
            ){
                if(isSelected){
                    Icon(imageVector = Icons.Default.Done,
                        contentDescription = "selected color",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                            .align(
                        Alignment.Center))
                }
            }
        }
    }
}







