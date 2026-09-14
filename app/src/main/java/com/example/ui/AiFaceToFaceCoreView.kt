package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.alexai.kxmpzq.R
import com.example.ui.theme.AlexPrimary
import com.example.ui.theme.AlexSecondary
import com.example.ui.theme.AlexSurface
import com.example.viewmodel.AlexState
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AiFaceToFaceCoreView(
    state: AlexState,
    isListening: Boolean,
    isSpeaking: Boolean,
    rmsLevel: Float = 0f,
    onFaceClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ai_face_anim")

    // Rotation for cyber reticle
    val reticleRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "reticle_rot"
    )

    // Pulse for state ring
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    // Blinking eye simulation (cycles every 3.6 seconds)
    val blinkAnim by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3600
                1f at 0
                1f at 3300
                0.08f at 3450
                1f at 3600
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "eye_blink"
    )

    // Scanning eye laser beam
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_laser"
    )

    // Active theme colors according to state
    val (statePrimary, stateSecondary) = when (state) {
        AlexState.SPEAKING -> Pair(Color(0xFF10B981), Color(0xFF06B6D4)) // Vibrant Emerald & Cyan
        AlexState.LISTENING -> Pair(Color(0xFF06B6D4), Color(0xFF38BDF8)) // Arc Cyan & Sky Blue
        AlexState.THINKING -> Pair(Color(0xFFA855F7), Color(0xFFF59E0B)) // Royal Purple & Solar Amber
        AlexState.ERROR -> Pair(Color(0xFFEF4444), Color(0xFFF97316)) // Crimson
        else -> Pair(AlexPrimary, AlexSecondary)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(175.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFaceClick
            )
            .testTag("ai_face_to_face_container")
    ) {
        // 1. Holographic Cyber HUD Outer Reticle
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2f - 4.dp.toPx()

            // Outer Dashed HUD Ring
            val radAngle = Math.toRadians(reticleRotation.toDouble())
            for (i in 0 until 12) {
                val angle = radAngle + i * (Math.PI / 6)
                val cosA = cos(angle).toFloat()
                val sinA = sin(angle).toFloat()
                val r1 = outerRadius - 6.dp.toPx()
                val r2 = outerRadius

                drawLine(
                    color = statePrimary.copy(alpha = if (i % 3 == 0) 0.85f else 0.4f),
                    start = Offset(center.x + r1 * cosA, center.y + r1 * sinA),
                    end = Offset(center.x + r2 * cosA, center.y + r2 * sinA),
                    strokeWidth = if (i % 3 == 0) 2.5.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Outer Concentric Orbit Arc
            drawArc(
                color = stateSecondary.copy(alpha = 0.35f * pulseAlpha),
                startAngle = reticleRotation,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2, outerRadius * 2),
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawArc(
                color = statePrimary.copy(alpha = 0.55f * pulseAlpha),
                startAngle = reticleRotation + 180f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2, outerRadius * 2),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Inner Glow Halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(statePrimary.copy(alpha = 0.18f * pulseAlpha), Color.Transparent),
                    center = center,
                    radius = outerRadius
                )
            )
        }

        // 2. Central High-Tech AI Avatar Disc
        Box(
            modifier = Modifier
                .size(118.dp)
                .clip(CircleShape)
                .border(
                    width = 2.4.dp,
                    brush = Brush.sweepGradient(listOf(statePrimary, stateSecondary, statePrimary)),
                    shape = CircleShape
                )
                .background(AlexSurface),
            contentAlignment = Alignment.Center
        ) {
            // Avatar Face Portrait
            Image(
                painter = painterResource(id = R.drawable.alex_app_icon_1789379287596),
                contentDescription = "Alex Face-to-Face Visage",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Holographic Cyber Mesh / Ambient Vignette Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                statePrimary.copy(alpha = 0.12f),
                                Color.Black.copy(alpha = 0.35f)
                            )
                        )
                    )
            )

            // 3. Cyber HUD Visor & Animated Blinking Eyes Across Eye Level
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .align(Alignment.Center)
                    .offset(y = (-7).dp)
            ) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val eyeSpan = 16.dp.toPx()
                val eyeWidth = 10.dp.toPx()
                val eyeHeight = (5.dp.toPx() * blinkAnim).coerceAtLeast(0.8f)

                // Semi-transparent Visor HUD Band
                drawRoundRect(
                    color = statePrimary.copy(alpha = 0.22f),
                    topLeft = Offset(cx - eyeSpan - eyeWidth - 4.dp.toPx(), cy - 7.dp.toPx()),
                    size = Size((eyeSpan + eyeWidth + 4.dp.toPx()) * 2f, 14.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )

                // Scanning laser line across visor
                drawLine(
                    color = stateSecondary.copy(alpha = 0.65f),
                    start = Offset(cx - eyeSpan - eyeWidth, cy + scanLineY),
                    end = Offset(cx + eyeSpan + eyeWidth, cy + scanLineY),
                    strokeWidth = 1.2.dp.toPx()
                )

                // Left Cyber Optical Iris
                drawOval(
                    color = statePrimary.copy(alpha = 0.9f),
                    topLeft = Offset(cx - eyeSpan - eyeWidth / 2f, cy - eyeHeight / 2f),
                    size = Size(eyeWidth, eyeHeight)
                )
                // Left pupil highlight
                if (blinkAnim > 0.4f) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 1.2.dp.toPx(),
                        center = Offset(cx - eyeSpan, cy - eyeHeight / 4f)
                    )
                }

                // Right Cyber Optical Iris
                drawOval(
                    color = statePrimary.copy(alpha = 0.9f),
                    topLeft = Offset(cx + eyeSpan - eyeWidth / 2f, cy - eyeHeight / 2f),
                    size = Size(eyeWidth, eyeHeight)
                )
                // Right pupil highlight
                if (blinkAnim > 0.4f) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.9f),
                        radius = 1.2.dp.toPx(),
                        center = Offset(cx + eyeSpan, cy - eyeHeight / 4f)
                    )
                }
            }

            // 4. Audio-Reactive Mouth Equalizer Waves Across Mouth Level
            AudioReactiveMouthBars(
                state = state,
                isSpeaking = isSpeaking,
                isListening = isListening,
                rmsLevel = rmsLevel,
                primaryColor = statePrimary,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = 26.dp)
                    .width(48.dp)
                    .height(18.dp)
            )
        }

        // 5. Floating Badge: FACE-TO-FACE Live Status
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AlexSurface.copy(alpha = 0.95f))
                .border(1.dp, statePrimary.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 2.5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(statePrimary)
                )
                Text(
                    text = when (state) {
                        AlexState.LISTENING -> "ফেস টু ফেস • শুনছি..."
                        AlexState.SPEAKING -> "ফেস টু ফেস • বলছি"
                        AlexState.THINKING -> "ফেস টু ফেস • প্রসেসিং"
                        else -> "ফেস টু ফেস • সক্রিয়"
                    },
                    color = statePrimary,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun AudioReactiveMouthBars(
    state: AlexState,
    isSpeaking: Boolean,
    isListening: Boolean,
    rmsLevel: Float,
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mouth_bars")

    // Harmonic wave phases for 7 bars
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mouth_wave"
    )

    Canvas(modifier = modifier) {
        val barCount = 7
        val spacing = size.width / (barCount + 1)
        val centerY = size.height / 2f
        val maxHalfHeight = size.height / 2f

        for (i in 0 until barCount) {
            val x = spacing * (i + 1)
            val offsetPhase = wavePhase + (i * 0.7f)
            val sinVal = abs(sin(offsetPhase))

            val barHeight = when (state) {
                AlexState.SPEAKING -> {
                    // Reactive to speaking harmonics
                    val base = 4.dp.toPx()
                    val dynamic = maxHalfHeight * (0.35f + 0.65f * sinVal)
                    (base + dynamic).coerceIn(4.dp.toPx(), maxHalfHeight * 2f)
                }
                AlexState.LISTENING -> {
                    // Soft pulsing listening wave
                    val base = 3.dp.toPx()
                    val dynamic = maxHalfHeight * (0.25f + 0.45f * sinVal)
                    (base + dynamic).coerceIn(3.dp.toPx(), maxHalfHeight * 1.5f)
                }
                AlexState.THINKING -> {
                    // Shifting wave pulse
                    val dynamic = maxHalfHeight * 0.5f * sinVal
                    (2.5.dp.toPx() + dynamic)
                }
                else -> {
                    // Idle subtle breathing pulse
                    2.dp.toPx() + (sinVal * 2.5.dp.toPx())
                }
            }

            val alpha = when (state) {
                AlexState.SPEAKING -> (0.6f + 0.4f * sinVal).coerceIn(0.5f, 1f)
                AlexState.LISTENING -> (0.5f + 0.35f * sinVal).coerceIn(0.4f, 0.95f)
                else -> 0.45f
            }

            drawLine(
                color = primaryColor.copy(alpha = alpha),
                start = Offset(x, centerY - barHeight / 2f),
                end = Offset(x, centerY + barHeight / 2f),
                strokeWidth = 2.4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
