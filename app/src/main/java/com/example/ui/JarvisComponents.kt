package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AlexState
import kotlin.math.sin

/**
 * Top-Left JARVIS Status HUD with live state icons & audio spectrum
 */
@Composable
fun JarvisStatusHud(
    state: AlexState,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "jarvis_hud_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hud_pulse"
    )

    Card(
        modifier = modifier
            .width(135.dp)
            .height(115.dp),
        colors = CardDefaults.cardColors(containerColor = AlexSurface.copy(alpha = 0.75f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AlexPrimary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "JARVIS AI ASSISTANT",
                color = AlexPrimary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // Listening state
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (state == AlexState.LISTENING) AlexPrimary else AlexTextSecondary.copy(alpha = 0.4f))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Listening...",
                        color = if (state == AlexState.LISTENING) AlexPrimary else AlexTextSecondary,
                        fontSize = 9.sp,
                        fontWeight = if (state == AlexState.LISTENING) FontWeight.Bold else FontWeight.Normal
                    )
                }

                // Thinking state
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (state == AlexState.THINKING) Color(0xFFA855F7) else AlexTextSecondary.copy(alpha = 0.4f))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Thinking...",
                        color = if (state == AlexState.THINKING) Color(0xFFA855F7) else AlexTextSecondary,
                        fontSize = 9.sp,
                        fontWeight = if (state == AlexState.THINKING) FontWeight.Bold else FontWeight.Normal
                    )
                }

                // Speaking state
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (state == AlexState.SPEAKING) Color(0xFF10B981) else AlexTextSecondary.copy(alpha = 0.4f))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Speaking...",
                        color = if (state == AlexState.SPEAKING) Color(0xFF10B981) else AlexTextSecondary,
                        fontSize = 9.sp,
                        fontWeight = if (state == AlexState.SPEAKING) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            // Audio Waveform Spectrum mini bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val barCount = 10
                for (i in 0 until barCount) {
                    val active = state == AlexState.LISTENING || state == AlexState.SPEAKING
                    val heightFactor = if (active) {
                        (0.2f + 0.8f * sin((i * 0.7f + pulse * 4f).toDouble()).toFloat().coerceAtLeast(0.1f))
                    } else 0.2f

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(heightFactor)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                if (state == AlexState.THINKING) Color(0xFFA855F7)
                                else if (state == AlexState.SPEAKING) Color(0xFF10B981)
                                else AlexPrimary
                            )
                    )
                }
            }
        }
    }
}

/**
 * Top-Right JARVIS Diagnostics HUD (Time, Weather, System status)
 */
@Composable
fun JarvisDiagnosticsHud(
    currentTime: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(140.dp)
            .height(115.dp),
        colors = CardDefaults.cardColors(containerColor = AlexSurface.copy(alpha = 0.75f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AlexSecondary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = currentTime,
                    color = AlexTextPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "28°C Partly Cloudy • Dhaka",
                    color = AlexSecondary,
                    fontSize = 8.5.sp
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                // Battery
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Battery: 78%", color = AlexTextSecondary, fontSize = 8.5.sp)
                }

                // Network
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Wifi, contentDescription = null, tint = AlexPrimary, modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Network: 5G Active", color = AlexTextSecondary, fontSize = 8.5.sp)
                }

                // Device Safety
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(11.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Device: Safe & Neural", color = AlexTextSecondary, fontSize = 8.5.sp)
                }
            }
        }
    }
}

/**
 * Bottom-Left Feature Shortcuts HUD Panel
 */
@Composable
fun JarvisFeaturesPanel(
    onFeatureClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val features = listOf(
        Triple("Open Apps", Icons.Default.Apps, AlexPrimary),
        Triple("Search Web", Icons.Default.Language, AlexSecondary),
        Triple("Maps", Icons.Default.Map, Color(0xFF10B981)),
        Triple("Play Music", Icons.Default.MusicNote, Color(0xFFA855F7)),
        Triple("Reminders", Icons.Default.Notifications, Color(0xFFF59E0B)),
        Triple("Settings", Icons.Default.Settings, AlexTextSecondary)
    )

    Card(
        modifier = modifier
            .width(115.dp),
        colors = CardDefaults.cardColors(containerColor = AlexSurface.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AlexPrimary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "FEATURES",
                color = AlexPrimary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            features.forEach { (name, icon, tint) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(AlexSurfaceVariant.copy(alpha = 0.5f))
                        .clickable { onFeatureClick(name) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = name,
                        tint = tint,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = name,
                        color = AlexTextPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * Bottom-Right Language Selector HUD Panel
 */
@Composable
fun JarvisLanguagePanel(
    currentLanguage: String,
    onSelectLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val languages = listOf("English", "বাংলা", "हिन्दी", "اردو", "தமிழ்", "Español")

    Card(
        modifier = modifier
            .width(105.dp),
        colors = CardDefaults.cardColors(containerColor = AlexSurface.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AlexSecondary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "LANGUAGE",
                color = AlexSecondary,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            languages.forEach { lang ->
                val isSelected = currentLanguage.equals(lang, ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isSelected) AlexPrimary.copy(alpha = 0.2f)
                            else AlexSurfaceVariant.copy(alpha = 0.4f)
                        )
                        .border(
                            1.dp,
                            if (isSelected) AlexPrimary else Color.Transparent,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectLanguage(lang) }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = lang,
                        color = if (isSelected) AlexPrimary else AlexTextPrimary,
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(AlexPrimary)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Animated Audio Waveform Spectrum Bars flanking the microphone button
 */
@Composable
fun JarvisWaveformVisualizer(
    state: AlexState,
    isLeft: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val isActive = state == AlexState.LISTENING || state == AlexState.SPEAKING
    val barColor = when (state) {
        AlexState.THINKING -> Color(0xFFA855F7)
        AlexState.SPEAKING -> Color(0xFF10B981)
        else -> AlexPrimary
    }

    Row(
        modifier = modifier
            .width(60.dp)
            .height(28.dp),
        horizontalArrangement = if (isLeft) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val bars = 6
        for (i in 0 until bars) {
            val idx = if (isLeft) (bars - 1 - i) else i
            val factor = if (isActive) {
                (0.25f + 0.75f * sin(phase + idx * 0.8).toFloat().coerceAtLeast(0.15f))
            } else {
                0.2f
            }

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(factor)
                    .padding(horizontal = 0.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor.copy(alpha = if (isActive) 0.9f else 0.35f))
            )
            if (i < bars - 1) Spacer(modifier = Modifier.width(3.dp))
        }
    }
}
