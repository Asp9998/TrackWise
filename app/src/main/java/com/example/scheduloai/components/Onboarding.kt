package com.example.scheduloai.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay


// ----------



data class OnboardingPageData(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val gradientColors: List<Color>,
    val accentColor: Color,
//    val features: List<String>
)


@Preview
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrackWiseOnboardingScreen(onFinished: () -> Unit = {}) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    val pages = listOf(
        OnboardingPageData(
            title = "Track Your\nHabits Daily",
            description = "Build lasting habits with our intuitive tracking system. Monitor your progress and celebrate small wins every day.",
            icon = Icons.Default.CheckCircle,
            gradientColors = listOf(
                Color(0xFFE91E63), // Pink
                Color(0xFFAD1457)
            ),
            accentColor = Color(0xFFE91E63)
//            features = listOf("Self Study", "Digital Detox", "Go For a Walk", "Drink Water")
        ),
        OnboardingPageData(
            title = "Achieve Your\nGoals Faster",
            description = "Set meaningful goals, break them into actionable steps, and track your journey to success.",
            icon = Icons.Default.Star,
            gradientColors = listOf(
                Color(0xFFFF9800), // Orange
                Color(0xFFE65100)
            ),
            accentColor = Color(0xFFFF9800),
//            features = listOf("Weight Loss", "Recipe App", "Personal Projects", "Skill Building")
        ),
        OnboardingPageData(
            title = "Smart Weekly\nPlanning",
            description = "Organize your week with intelligent scheduling. Balance work, habits, and personal time effortlessly.",
            icon = Icons.Default.CalendarToday,
            gradientColors = listOf(
                Color(0xFF673AB7), // Purple
                Color(0xFF4527A0)
            ),
            accentColor = Color(0xFF673AB7),
//            features = listOf("Morning Workout", "Job Schedule", "Meal Planning", "Study Time")
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Animated background
        AnimatedBackground(pagerState.currentPage)

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onFinished,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.White.copy(alpha = 0.8f)
                    )
                ) {
                    Text(
                        "Skip",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                OnboardingPageContent(
                    pageData = pages[page],
                    pageIndex = page,
                    currentPage = pagerState.currentPage
                )
            }

            // Bottom section with indicators and navigation
            BottomNavigationSection(
                pagerState = pagerState,
                pageCount = pages.size,
                currentPageData = pages[pagerState.currentPage],
                onNext = {
                    if (pagerState.currentPage == pages.size - 1) {
                        onFinished()
                    } else {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun AnimatedBackground(currentPage: Int) {
    val colors = listOf(
        listOf(Color(0xFFE91E63), Color(0xFFAD1457)),
        listOf(Color(0xFFFF9800), Color(0xFFE65100)),
        listOf(Color(0xFF673AB7), Color(0xFF4527A0))
    )

    val animatedColors by animateColorAsState(
        targetValue = colors[currentPage][0],
        animationSpec = tween(800),
        label = "background_color"
    )

    val animatedColors2 by animateColorAsState(
        targetValue = colors[currentPage][1],
        animationSpec = tween(800),
        label = "background_color_2"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedColors.copy(alpha = 0.3f),
                        animatedColors2.copy(alpha = 0.1f),
                        Color.Black
                    ),
                    center = Offset(0.3f, 0.2f),
                    radius = 1000f
                )
            )
    )
}

@Composable
fun OnboardingPageContent(
    pageData: OnboardingPageData,
    pageIndex: Int,
    currentPage: Int
) {
    val isVisible = pageIndex == currentPage

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(600)) + slideInHorizontally(
            animationSpec = tween(600),
            initialOffsetX = { it / 2 }
        ),
        exit = fadeOut(animationSpec = tween(400))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Icon with animated background
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                // Pulsing background circle
                var isAnimating by remember { mutableStateOf(false) }

                LaunchedEffect(isVisible) {
                    if (isVisible) {
                        isAnimating = true
                    }
                }

                val animatedScale by animateFloatAsState(
                    targetValue = if (isAnimating) 1f else 0.8f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse_animation"
                )

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .scale(animatedScale)
                        .background(
                            brush = Brush.radialGradient(
                                colors = pageData.gradientColors.map { it.copy(alpha = 0.3f) }
                            ),
                            shape = CircleShape
                        )
                )

                Icon(
                    imageVector = pageData.icon,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = pageData.accentColor
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Title with gradient effect
            Text(
                text = pageData.title,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color.White,
                lineHeight = 36.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Description
            Text(
                text = pageData.description,
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
                color = Color.White.copy(alpha = 0.8f),
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

//            Spacer(modifier = Modifier.height(40.dp))
//
//            // Feature preview cards
//            LazyRow(
//                horizontalArrangement = Arrangement.spacedBy(12.dp),
//                contentPadding = PaddingValues(horizontal = 16.dp),
//                modifier = Modifier.fillMaxWidth()
//            ) {
//                items(pageData.features.size) { index ->
//                    FeatureCard(
//                        text = pageData.features[index],
//                        accentColor = pageData.accentColor,
//                        delay = index * 100
//                    )
//                }
//            }
        }
    }
}

@Composable
fun FeatureCard(
    text: String,
    accentColor: Color,
    delay: Int
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(delay.toLong())
        isVisible = true
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            animationSpec = tween(500),
            initialOffsetY = { it }
        ) + fadeIn(animationSpec = tween(500))
    ) {
        Card(
            modifier = Modifier
                .width(120.dp)
                .height(50.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.1f)
            ),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun BottomNavigationSection(
    pagerState: PagerState,
    pageCount: Int,
    currentPageData: OnboardingPageData,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 24.dp)
    ) {
        // Page indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pageCount) { index ->
                val isSelected = pagerState.currentPage == index

                val animatedWidth by animateDpAsState(
                    targetValue = if (isSelected) 32.dp else 8.dp,
                    animationSpec = tween(300),
                    label = "indicator_width"
                )

                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .width(animatedWidth)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (isSelected)
                                currentPageData.accentColor
                            else
                                Color.White.copy(alpha = 0.3f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Next/Get Started button
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = currentPageData.accentColor
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (pagerState.currentPage == pageCount - 1) "Get Started" else "Next",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )

                if (pagerState.currentPage != pageCount - 1) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
