package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.RetroBurgundy
import com.example.ui.theme.RetroCoral
import com.example.ui.theme.RetroOutline
import com.example.ui.theme.RetroTeal
import com.example.ui.theme.RetroYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// Represents a physical animated particle
data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val color: Color,
    val size: Float,
    var rotation: Float,
    val rotationSpeed: Float,
    var alpha: Float,
    val shapeType: Int // 0: Circle/Rupee, 1: Star, 2: Heart, 3: Triangle/Cross
)

@Composable
fun MoneyAnimationOverlay(
    amount: Double,
    isIncome: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Let's configure particle list
    val particles = remember { mutableStateListOf<Particle>() }
    val scope = rememberCoroutineScope()

    // Animation values for scale, bounce, and alpha
    val scaleAnim = remember { Animatable(0f) }
    val textYOffsetAnim = remember { Animatable(100f) }
    val overlayAlpha = remember { Animatable(0f) }
    val greenGlowPulse = rememberInfiniteTransition(label = "glow").animateFloat(
        initialValue = 0.6f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    // Setup active coroutine logic for particle system and overall timeline
    LaunchedEffect(isIncome) {
        // Fade in entire overlay
        scope.launch {
            overlayAlpha.animateTo(1f, animationSpec = tween(300))
        }

        // Spring scale animation for the main emoji/thumbs indicator
        scope.launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        // Animate text slide-up & settle
        scope.launch {
            textYOffsetAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }

        // Populate particle list with 45 unique high-fidelity particles
        val colors = if (isIncome) {
            listOf(
                RetroTeal,
                RetroYellow,
                Color(0xFF4CAF50), // Emerald Green
                Color(0xFF81C784), // Light Green
                Color(0xFFCDDC39)  // Lime Green
            )
        } else {
            listOf(
                RetroCoral,
                RetroBurgundy,
                Color(0xFFE57373), // Red Coral
                Color(0xFFD32F2F), // Blood Red
                Color(0xFFFFB74D)  // Dark Orange
            )
        }

        for (i in 0 until 45) {
            particles.add(
                Particle(
                    x = Random.nextFloat() * 800f + 100f, // Center-bound
                    y = -50f - (Random.nextFloat() * 300f), // Spawn above
                    vx = (Random.nextFloat() - 0.5f) * 12f, // horizontal drift
                    vy = Random.nextFloat() * 15f + 8f, // downward velocity
                    color = colors.random(),
                    size = Random.nextFloat() * 24f + 16f,
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = (Random.nextFloat() - 0.5f) * 8f,
                    alpha = 1.0f,
                    shapeType = Random.nextInt(4)
                )
            )
        }

        // 60 FPS Physics loop running for 2.6 seconds
        var elapsed = 0L
        while (elapsed < 2600) {
            delay(16) // ~60fps
            elapsed += 16
            // Apply physics updates to all active particles
            for (i in particles.indices) {
                val p = particles[i]
                p.x += p.vx
                p.y += p.vy
                p.rotation += p.rotationSpeed
                p.vy += 0.15f // simulated gravity!
                if (elapsed > 1800) {
                    p.alpha = maxOf(0f, p.alpha - 0.03f) // Fade out particles near end
                }
            }
        }

        // Fade out overlay entirely
        overlayAlpha.animateTo(0f, animationSpec = tween(400))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = overlayAlpha.value * 0.45f))
            .alpha(overlayAlpha.value),
        contentAlignment = Alignment.Center
    ) {
        // Falling Particle Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                if (p.alpha <= 0f) return@forEach

                withTransform({
                    translate(p.x, p.y)
                    rotate(p.rotation)
                }) {
                    when (p.shapeType) {
                        0 -> {
                            // Circle or shiny golden token
                            drawCircle(
                                color = p.color.copy(alpha = p.alpha),
                                radius = p.size / 2
                            )
                            drawCircle(
                                color = RetroOutline.copy(alpha = p.alpha),
                                radius = p.size / 2,
                                style = Stroke(width = 2f)
                            )
                        }
                        1 -> {
                            // Sparkle / Star shape
                            val path = Path().apply {
                                val cx = 0f
                                val cy = 0f
                                val outerRadius = p.size / 2
                                val innerRadius = outerRadius / 2
                                val points = 5
                                var angle = -Math.PI / 2
                                val angleStep = Math.PI / points
                                
                                moveTo(
                                    (cx + outerRadius * Math.cos(angle)).toFloat(),
                                    (cy + outerRadius * Math.sin(angle)).toFloat()
                                )
                                for (i in 0 until points * 2) {
                                    val r = if (i % 2 == 0) innerRadius else outerRadius
                                    angle += angleStep
                                    lineTo(
                                        (cx + r * Math.cos(angle)).toFloat(),
                                        (cy + r * Math.sin(angle)).toFloat()
                                    )
                                }
                                close()
                            }
                            drawPath(
                                path = path,
                                color = p.color.copy(alpha = p.alpha)
                            )
                            drawPath(
                                path = path,
                                color = RetroOutline.copy(alpha = p.alpha),
                                style = Stroke(width = 2f)
                            )
                        }
                        2 -> {
                            // Heart Shape
                            val path = Path().apply {
                                val w = p.size
                                val h = p.size
                                moveTo(0f, -h / 4)
                                cubicTo(-w / 2, -h / 2, -w, 0f, 0f, h / 2)
                                cubicTo(w, 0f, w / 2, -h / 2, 0f, -h / 4)
                                close()
                            }
                            drawPath(
                                path = path,
                                color = p.color.copy(alpha = p.alpha)
                            )
                            drawPath(
                                path = path,
                                color = RetroOutline.copy(alpha = p.alpha),
                                style = Stroke(width = 2f)
                            )
                        }
                        3 -> {
                            if (isIncome) {
                                // Triangle Confetti
                                val path = Path().apply {
                                    moveTo(0f, -p.size / 2)
                                    lineTo(-p.size / 2, p.size / 2)
                                    lineTo(p.size / 2, p.size / 2)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    color = p.color.copy(alpha = p.alpha)
                                )
                                drawPath(
                                    path = path,
                                    color = RetroOutline.copy(alpha = p.alpha),
                                    style = Stroke(width = 2f)
                                )
                            } else {
                                // Cross shape for cash out
                                val hs = p.size / 2
                                val t = p.size / 5
                                val path = Path().apply {
                                    moveTo(-hs, -t)
                                    lineTo(-t, -t)
                                    lineTo(-t, -hs)
                                    lineTo(t, -hs)
                                    lineTo(t, -t)
                                    lineTo(hs, -t)
                                    lineTo(hs, t)
                                    lineTo(t, t)
                                    lineTo(t, hs)
                                    lineTo(-t, hs)
                                    lineTo(-t, t)
                                    lineTo(-hs, t)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    color = p.color.copy(alpha = p.alpha)
                                )
                                drawPath(
                                    path = path,
                                    color = RetroOutline.copy(alpha = p.alpha),
                                    style = Stroke(width = 2f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Center Content Card (Spring Bouncy Thumbs-up/down + Text badge)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .scale(scaleAnim.value)
                .offset(y = textYOffsetAnim.value.dp)
                .padding(24.dp)
        ) {
            // Neon Glow ring / bubble behind the central indicator
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(150.dp)
                    .background(
                        color = if (isIncome) {
                            Color(0xFFE2F9EB).copy(alpha = greenGlowPulse.value)
                        } else {
                            Color(0xFFFCE8E6).copy(alpha = greenGlowPulse.value)
                        },
                        shape = CircleShape
                    )
                    .border(
                        width = 4.dp,
                        color = if (isIncome) RetroTeal else RetroCoral,
                        shape = CircleShape
                    )
            ) {
                // Giant indicator icon
                Icon(
                    imageVector = if (isIncome) Icons.Default.ThumbUp else Icons.Default.ThumbDown,
                    contentDescription = null,
                    tint = if (isIncome) RetroTeal else RetroCoral,
                    modifier = Modifier
                        .size(72.dp)
                        .scale(if (isIncome) 1.0f else -1.0f) // Thumbs Down flips it vertically!
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Text Banner card styled in classic Scribble Retro Doodle fashion
            Box {
                // 3D Shadow
                Box(
                    modifier = Modifier
                        .width(280.dp)
                        .height(84.dp)
                        .offset(6.dp, 6.dp)
                        .background(color = RetroOutline, shape = RoundedCornerShape(18.dp))
                )
                // Foreground layout
                Column(
                    modifier = Modifier
                        .width(280.dp)
                        .height(84.dp)
                        .background(color = Color.White, shape = RoundedCornerShape(18.dp))
                        .border(width = 2.5.dp, color = RetroOutline, shape = RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isIncome) "CHA-CHING! 🎉" else "CASHED OUT 💸",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        ),
                        color = if (isIncome) RetroTeal else RetroCoral
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isIncome) "+ ₹$amount" else "- ₹$amount",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp
                        ),
                        color = RetroOutline
                    )
                }
            }
        }
    }
}
