@file:OptIn(ExperimentalAnimationApi::class)

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ConfettiParticle(
    val color: Color,
    val startX: Float,
    val startY: Float,
    val initialVelocityX: Float,
    val initialVelocityY: Float,
    val rotationSpeed: Float,
    val size: Float,
    val gravity: Float = 800f // Gravity acceleration
)

@Composable
fun ConfettiAnimation(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    duration: Int = 6000, // Slightly longer duration for more particles
    particleCount: Int = 120 // Particles per burst (120 x 3 = 360 total particles)
) {
    var particles by remember { mutableStateOf<List<ConfettiParticle>>(emptyList()) }

    // Use infinite repeatable animation for time-based physics
    val animationTime by animateFloatAsState(
        targetValue = if (isVisible) duration.toFloat() else 0f,
        animationSpec = if (isVisible) {
            tween(duration, easing = LinearEasing)
        } else {
            tween(0)
        },
        finishedListener = {
            if (it == 0f) particles = emptyList()
        }
    )

    LaunchedEffect(isVisible) {
        if (isVisible) {
            particles = generateTripleBurstConfetti(particleCount)
        }
    }

    if (particles.isNotEmpty()) {
        Canvas(modifier = modifier.fillMaxSize()) {
            drawBurstConfetti(particles, animationTime / 1000f, size) // Convert to seconds
        }
    }
}

private fun generateTripleBurstConfetti(particlesPerBurst: Int): List<ConfettiParticle> {
    val colors = listOf(
        Color(0xFFEC2E2E), // Red
        Color(0xFF4ECDC4), // Teal
        Color(0xFF45B7D1), // Blue
        Color(0xFF96CEB4), // Green
        Color(0xFFFECA57), // Yellow
        Color(0xFFFF9FF3), // Pink
        Color(0xFF54A0FF), // Light Blue
        Color(0xFF5F27CD), // Purple
        Color(0xFFFF7675), // Light Red
        Color(0xFF6C5CE7), // Violet
        Color(0xFFFFD93D), // Bright Yellow
        Color(0xFF24BE43), // Light Green
        Color(0xFFFF8A80), // Light Pink
        Color(0xFF82B1FF), // Sky Blue
        Color(0xFFE1BEE7)  // Lavender
    )

    val allParticles = mutableListOf<ConfettiParticle>()

    // Define burst positions: Left (0.2), Center (0.5), Right (0.8)
    val burstPositions = listOf(0.2f, 0.5f, 0.8f)

    burstPositions.forEach { centerX ->
        // Generate particles for each burst position
        val burstParticles = (0 until particlesPerBurst).map {
            // Create fountain burst effect with wider spread area
            val burstRadius = 100f // Burst radius for each individual burst
            val burstAngle = Random.nextFloat() * 2 * Math.PI // Full 360 degrees for initial spread

            // Random starting position within the burst radius
            val startXOffset = cos(burstAngle).toFloat() * Random.nextFloat() * burstRadius
            val startYOffset = sin(burstAngle).toFloat() * Random.nextFloat() * burstRadius * 0.0f // Flatter burst area

            // Main trajectory angle - 180 degrees downward arc
            val trajectoryAngle = Random.nextFloat() * Math.PI // 0 to π radians (180 degrees)
            val burstSpeed = Random.nextFloat() * 500 + 350 // Burst speed (350-850)

            ConfettiParticle(
                color = colors.random(),
                startX = centerX + (startXOffset / 1000f), // Burst center + random offset within burst area
                startY = 0.00f + (startYOffset / 1000f), // Slightly below top + random offset
                initialVelocityX = (cos(trajectoryAngle) * burstSpeed).toFloat(), // Horizontal component
                initialVelocityY = (sin(trajectoryAngle) * burstSpeed).toFloat(), // Vertical component (always positive = downward)
                rotationSpeed = (Random.nextFloat() - 0.5f) * 900, // Faster rotation
                size = Random.nextFloat() * 18 + 8, // Particle size (8-26dp)
                gravity = Random.nextFloat() * 300 + 500 // Gravity variation (500-800)
            )
        }
        allParticles.addAll(burstParticles)
    }

    return allParticles
}

private fun DrawScope.drawBurstConfetti(
    particles: List<ConfettiParticle>,
    timeSeconds: Float,
    canvasSize: androidx.compose.ui.geometry.Size
) {
    particles.forEach { particle ->
        // Physics calculations - realistic projectile motion
        val startX = particle.startX * canvasSize.width
        val startY = particle.startY * canvasSize.height

        // Position = initial position + initial velocity * time + 0.5 * acceleration * time²
        val currentX = startX + particle.initialVelocityX * timeSeconds
        val currentY = startY + particle.initialVelocityY * timeSeconds + 0.5f * particle.gravity * timeSeconds * timeSeconds

        val rotation = particle.rotationSpeed * timeSeconds

        // Only draw if particle hasn't fallen too far below screen
        if (currentY < canvasSize.height + 150) {
            // Handle horizontal wrapping for particles that go off-screen
            val wrappedX = when {
                currentX < -particle.size -> currentX + canvasSize.width + particle.size * 2
                currentX > canvasSize.width + particle.size -> currentX - canvasSize.width - particle.size * 2
                else -> currentX
            }

            rotate(rotation, Offset(wrappedX, currentY)) {
                // Draw as rounded rectangle for better confetti shape
                drawRoundRect(
                    color = particle.color,
                    topLeft = Offset(
                        wrappedX - particle.size / 2,
                        currentY - particle.size / 2
                    ),
                    size = androidx.compose.ui.geometry.Size(particle.size, particle.size),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(particle.size * 0.2f)
                )
            }
        }
    }
}