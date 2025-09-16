package com.example.scheduloai.ui.theme

import androidx.compose.ui.graphics.Color

sealed class ThemeColor(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,

    val titleText: Color,
    val bodyText: Color,

    val bottomNavBarBackground: Color,
    val selectedIcon: Color,
    val fadeIcon: Color,
    val todayColor: Color,

    val arcBackground : Color,
    val goalCard: Color,
    val goalCardChild: Color,

    val highPriority: Color,
    val mediumPriority: Color,
    val lowPriority: Color,

    val goalAnimationBackground: Color,
    val goalProgressBar: Color

){

    object Day: ThemeColor(
        background = Color.White,
        surface = Color(0xFFF7F8FA),
        surfaceVariant = Color(0xFFEEEFFD),
        primary = Color(0xFF6366F1),

        titleText = Color.Black,
        bodyText = Color.White,

        bottomNavBarBackground = Color(0xFFF0EFF5),
        selectedIcon = Color(0xFF4F46E5),
        fadeIcon = Color(0xFF4F46E5).copy(alpha = 0.4f),
        todayColor = Color(0xFFD9F7FF),

        arcBackground = Color(0xFFA7F3D0),

        goalCard = Color(0xFFF7F8FA),
        goalCardChild = Color(0xFFEEEFFD),

        highPriority = Color(0xFFE53E3E),
        mediumPriority = Color(0xFFFF8C00),
        lowPriority = Color(0xFF10B981),

        goalAnimationBackground = Color(0xFFE8F5E8),
        goalProgressBar = Color(0xFF66BB6A)


    )

    object Night: ThemeColor(
        background = Color.Black,
        surface = Color(0xFF121212),
        surfaceVariant = Color(0xFF1A1A1A),
        primary = Color(0xFF6366F1),

        titleText = Color.White,
        bodyText = Color.White,

        bottomNavBarBackground = Color(0xFF121212),
        selectedIcon = Color(0xFF818CF8),
        fadeIcon = Color(0xFF818CF8).copy(0.3f),
        todayColor = Color(0xFF2A3F42),

        arcBackground = Color(0xFF03543F),

        goalCard = Color(0xFF1A1A1A),
        goalCardChild = Color(0xFF303134),

        highPriority = Color(0xFFB33A3A),
        mediumPriority = Color(0xFFCC6A00),
        lowPriority = Color(0xFF3A8C3A),

        goalAnimationBackground = Color(0xFF1B2B1B),
        goalProgressBar = Color(0xFF2E7D32)


    )

}