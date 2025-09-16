package com.example.scheduloai.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.scheduloai.screens.settings.SettingScreenViewModel

private val DarkColorScheme = darkColorScheme(
    background = ThemeColor.Night.background,
    surface = ThemeColor.Night.surface,
    surfaceVariant = ThemeColor.Night.surfaceVariant,
    primary = ThemeColor.Night.primary,

    onPrimary = ThemeColor.Night.titleText,
    onSecondary = ThemeColor.Night.bodyText,

    // for bottomNavBar and icon
    secondary = ThemeColor.Night.bottomNavBarBackground,
    tertiary =ThemeColor.Night.selectedIcon,
    onTertiary = ThemeColor.Night.fadeIcon,

    onTertiaryContainer = ThemeColor.Night.todayColor,

    surfaceContainerLow = ThemeColor.Night.arcBackground,
    primaryContainer = ThemeColor.Night.goalCard,
    secondaryContainer = ThemeColor.Night.goalCardChild,

    surfaceContainerLowest = ThemeColor.Night.highPriority,
    surfaceContainerHigh = ThemeColor.Night.mediumPriority,
    surfaceContainerHighest = ThemeColor.Night.lowPriority,

    inverseSurface = ThemeColor.Night.goalAnimationBackground,
    inverseOnSurface = ThemeColor.Night.goalProgressBar


)

private val LightColorScheme = lightColorScheme(

    background = ThemeColor.Day.background,
    surface = ThemeColor.Day.surface,
    surfaceVariant = ThemeColor.Day.surfaceVariant,
    primary = ThemeColor.Day.primary,


    onPrimary = ThemeColor.Day.titleText,
    onSecondary = ThemeColor.Day.bodyText,

    secondary = ThemeColor.Day.bottomNavBarBackground,
    tertiary = ThemeColor.Day.selectedIcon,
    onTertiary = ThemeColor.Day.fadeIcon,
    onTertiaryContainer = ThemeColor.Day.todayColor,

    surfaceContainerLow = ThemeColor.Day.arcBackground,
    primaryContainer = ThemeColor.Day.goalCard,
    secondaryContainer = ThemeColor.Day.goalCardChild,

    surfaceContainerLowest = ThemeColor.Day.highPriority,
    surfaceContainerHigh = ThemeColor.Day.mediumPriority,
    surfaceContainerHighest = ThemeColor.Day.lowPriority,

    inverseSurface = ThemeColor.Day.goalAnimationBackground,
    inverseOnSurface = ThemeColor.Day.goalProgressBar
)

@Composable
fun TrackWiseTheme(
    viewModel: SettingScreenViewModel = hiltViewModel(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

    val context = LocalContext.current

    // Get saved theme from SharedPreferences
    val themePref = viewModel.theme.collectAsState()

    // Determine darkTheme based on preference
    val darkTheme = when (themePref.value) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemInDarkTheme() // "automatic"
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
