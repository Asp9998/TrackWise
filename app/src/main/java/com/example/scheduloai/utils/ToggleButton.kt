package com.example.scheduloai.utils

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun CustomToggleButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 52.dp,
    height: Dp = 32.dp,
    checkedTrackColor: Color = MaterialTheme.colorScheme.primary,
    uncheckedTrackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    thumbColor: Color = MaterialTheme.colorScheme.onPrimary.copy(0.5f),
    thumbSize: Dp = 24.dp,
    borderWidth: Dp = 1.dp,
    borderColor: Color = Color.Gray.copy(alpha = 0.5f)
) {
    val interactionSource = remember { MutableInteractionSource() }
    
    // Calculate the track padding to ensure the thumb fits properly
    val padding = (height - thumbSize) / 2
    
    // Calculate the offset for the thumb when checked
    val thumbOffset = width - thumbSize - padding * 2
    
    // Animate the thumb position
    val offset by animateDpAsState(
        targetValue = if (checked) thumbOffset else 0.dp,
        label = "thumbOffset"
    )

    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(height / 2))
            .background(if (checked) checkedTrackColor else uncheckedTrackColor)
            .border(
                width = borderWidth,
                color = borderColor,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(height / 2)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                onCheckedChange(!checked)
            }
    ) {
        // Thumb
        Box(
            modifier = Modifier
                .padding(start = padding + offset, top = padding, bottom = padding)
                .size(thumbSize)
                .clip(CircleShape)
                .background(thumbColor)
        )
    }
}

/**
 * A simpler version of the CustomToggleButton with a stateful implementation.
 */
@Composable
fun StatefulCustomToggleButton(
    initialValue: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    width: Dp = 52.dp,
    height: Dp = 32.dp,
    checkedTrackColor: Color = MaterialTheme.colorScheme.primary,
    uncheckedTrackColor: Color = Color.LightGray,
    thumbColor: Color = Color.White,
    thumbSize: Dp = 24.dp
) {
    var checked by remember { mutableStateOf(initialValue) }
    
    CustomToggleButton(
        checked = checked,
        onCheckedChange = {
            checked = it
            onCheckedChange(it)
        },
        modifier = modifier,
        width = width,
        height = height,
        checkedTrackColor = checkedTrackColor,
        uncheckedTrackColor = uncheckedTrackColor,
        thumbColor = thumbColor,
        thumbSize = thumbSize
    )
}

@Preview(showBackground = true)
@Composable
fun CustomToggleButtonPreview() {
    Surface(
        modifier = Modifier.padding(16.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            StatefulCustomToggleButton()
        }
    }
} 