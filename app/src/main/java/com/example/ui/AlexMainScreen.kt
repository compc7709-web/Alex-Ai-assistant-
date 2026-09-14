package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import com.example.viewmodel.AlexState
import com.example.viewmodel.AlexViewModel
import com.example.viewmodel.CenterDisplayMode
import com.example.viewmodel.HologramModel
import com.example.viewmodel.MarkDisplayConfig
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlexMainScreen(
    viewModel: AlexViewModel,
    onOpenSettings: () -> Unit,
    onOpenVision: () -> Unit,
    onOpenDebug: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val transcript by viewModel.transcript.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val currentHologramModel by viewModel.hologramModel.collectAsState()
    val centerDisplayMode by viewModel.centerDisplayMode.collectAsState()
    val markConfigs by viewModel.markConfigs.collectAsState()
    val currentMarkConfig = markConfigs[currentHologramModel] ?: MarkDisplayConfig()
    val showHudPanels by viewModel.showHudPanels.collectAsState()

    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicPermission = isGranted
        viewModel.updateHardwarePermissionState("record_audio", isGranted)
        if (isGranted) {
            viewModel.toggleListening()
        }
    }

    val onMicClick: () -> Unit = {
        if (!hasMicPermission) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        } else {
            viewModel.toggleListening()
        }
    }

    val isSpeechListening by viewModel.isSpeechListening.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val speechStatus by viewModel.speechStatus.collectAsState()
    val lastRecognizedText by viewModel.lastRecognizedText.collectAsState()

    val showAppsSheet by viewModel.showAppsSheet.collectAsState()
    val showWebSearchSheet by viewModel.showWebSearchSheet.collectAsState()
    val showRemindersSheet by viewModel.showRemindersSheet.collectAsState()
    val showDiagnosticsSheet by viewModel.showDiagnosticsSheet.collectAsState()

    var textInput by remember { mutableStateOf("") }
    var showTranscript by remember { mutableStateOf(false) }
    val systemPoweredOn by viewModel.globalSystemPower.collectAsState()

    val currentTime = remember {
        SimpleDateFormat("HH:mm • MMM dd, yyyy", Locale.getDefault()).format(Date())
    }

    val lastAlexMessage = remember(transcript) {
        transcript.lastOrNull { it.first == "Alex" }?.second
    }

    val infiniteTransition = rememberInfiniteTransition(label = "jarvis_main_transition")
    val micPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (state == AlexState.LISTENING) 600 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mic_pulse"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (systemPoweredOn) AlexPrimary else Color.Red)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ALEX • BALUCHAR EDITION",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AlexTextPrimary,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "JARVIS 3D HOLOGRAPHIC INTERFACE",
                                style = MaterialTheme.typography.labelSmall,
                                color = AlexPrimary,
                                fontSize = 9.sp,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenVision, modifier = Modifier.testTag("vision_button")) {
                        Icon(Icons.Default.Videocam, contentDescription = "Vision", tint = AlexPrimary)
                    }
                    IconButton(onClick = onOpenDebug, modifier = Modifier.testTag("debug_button")) {
                        Icon(Icons.Default.Terminal, contentDescription = "Debug", tint = AlexSecondary)
                    }
                    IconButton(onClick = { viewModel.toggleHudPanels(!showHudPanels) }) {
                        Icon(
                            imageVector = if (showHudPanels) Icons.Default.Dashboard else Icons.Default.DashboardCustomize,
                            contentDescription = "Toggle HUD",
                            tint = AlexPrimary
                        )
                    }
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("settings_button")) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = AlexTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AlexBackground)
            )
        },
        containerColor = AlexBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AlexBackground, Color(0xFF030712), AlexBackground)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Top HUD Panels (JARVIS Status on Left, Diagnostics on Right)
                if (showHudPanels && systemPoweredOn) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        JarvisStatusHud(
                            state = state,
                            modifier = Modifier.clickable { onMicClick() }
                        )
                        JarvisDiagnosticsHud(
                            currentTime = currentTime,
                            modifier = Modifier.clickable { viewModel.toggleDiagnosticsSheet(true) }
                        )
                    }
                }

                // 2. Display Mode Selector & 5 Mark Quick Selector
                if (systemPoweredOn) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Display Mode Switcher (শুধু ৩ডি হলোগ্রাম vs মাঝখানে এআই ফেস টু ফেস)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(AlexSurfaceVariant.copy(alpha = 0.8f))
                                .border(1.dp, AlexPrimary.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Pure Hologram Mode Button
                            val isPure = centerDisplayMode == CenterDisplayMode.PURE_HOLOGRAM
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isPure) AlexPrimary.copy(alpha = 0.25f) else Color.Transparent)
                                    .border(
                                        width = if (isPure) 1.2.dp else 0.dp,
                                        color = if (isPure) AlexPrimary else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.setCenterDisplayMode(CenterDisplayMode.PURE_HOLOGRAM) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ViewInAr,
                                        contentDescription = "Pure Hologram",
                                        tint = if (isPure) AlexPrimary else AlexTextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "শুধু ৩ডি হলোগ্রাম",
                                        color = if (isPure) AlexPrimary else AlexTextSecondary,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isPure) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }

                            // Face to Face Mode Button
                            val isFace = centerDisplayMode == CenterDisplayMode.FACE_TO_FACE
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isFace) AlexSecondary.copy(alpha = 0.25f) else Color.Transparent)
                                    .border(
                                        width = if (isFace) 1.2.dp else 0.dp,
                                        color = if (isFace) AlexSecondary else Color.Transparent,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.setCenterDisplayMode(CenterDisplayMode.FACE_TO_FACE) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = "Face to Face",
                                        tint = if (isFace) AlexSecondary else AlexTextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "মাঝখানে এআই ফেস টু ফেস",
                                        color = if (isFace) AlexSecondary else AlexTextSecondary,
                                        fontSize = 10.5.sp,
                                        fontWeight = if (isFace) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        // Mark I to V 5 Design Option Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val markLabels = listOf("Mk-I", "Mk-II", "Mk-III", "Mk-IV", "Mk-V")
                            HologramModel.values().forEachIndexed { index, m ->
                                val isSelected = currentHologramModel == m
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 3.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) AlexPrimary.copy(alpha = 0.22f)
                                            else AlexSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            width = if (isSelected) 1.2.dp else 0.8.dp,
                                            color = if (isSelected) AlexPrimary else AlexTextSecondary.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { viewModel.setHologramModel(m) }
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = markLabels.getOrElse(index) { "Mk-${index+1}" },
                                        color = if (isSelected) AlexPrimary else AlexTextSecondary,
                                        fontSize = 9.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Center 3D Holographic Display Section with Left Features & Right Languages
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left HUD: Features shortcuts
                    if (showHudPanels && systemPoweredOn) {
                        JarvisFeaturesPanel(
                            onFeatureClick = { feature ->
                                if (feature == "Settings") {
                                    onOpenSettings()
                                } else {
                                    viewModel.executeFeatureShortcut(feature)
                                }
                            }
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    // Central 3D Holographic Core (Globe + Rings + Avatar)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(240.dp)
                            .clickable(enabled = systemPoweredOn) { onMicClick() }
                            .testTag("alex_3d_model")
                    ) {
                        if (systemPoweredOn) {
                            // 3D Holographic Core (Selected Model: Planetary / Tesseract / Neural / Singularity / Merkaba)
                            HolographicCoreView(
                                state = state,
                                isSystemOn = systemPoweredOn,
                                modifier = Modifier.fillMaxSize(),
                                model = currentHologramModel,
                                config = currentMarkConfig
                            )

                            // Display either Center AI Face-to-Face or Pure Hologram Unobstructed
                            if (centerDisplayMode == CenterDisplayMode.FACE_TO_FACE) {
                                // Dynamic Animated Audio-Reactive AI Face-to-Face Visage
                                AiFaceToFaceCoreView(
                                    state = state,
                                    isListening = isSpeechListening,
                                    isSpeaking = isSpeaking,
                                    rmsLevel = 0f,
                                    onFaceClick = onMicClick
                                )
                            } else {
                                // Pure Hologram Unobstructed: Center is 100% transparent and clear
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .offset(y = 10.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AlexSurface.copy(alpha = 0.95f))
                                        .border(1.dp, AlexPrimary.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(AlexPrimary)
                                        )
                                        Text(
                                            text = "শুধু ৩ডি হলোগ্রাম • ${currentHologramModel.badge}",
                                            color = AlexPrimary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            // Offline State
                            Box(
                                modifier = Modifier
                                    .size(140.dp)
                                    .clip(CircleShape)
                                    .background(AlexSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.PowerOff,
                                        contentDescription = "System Off",
                                        tint = AlexTextSecondary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("OFFLINE", color = AlexTextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    // Right HUD: Multilingual Selector
                    if (showHudPanels && systemPoweredOn) {
                        JarvisLanguagePanel(
                            currentLanguage = currentLanguage,
                            onSelectLanguage = { lang ->
                                viewModel.setLanguage(lang)
                            }
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                }

                // Quick Front Hologram Model Selector (Mark I, II, III, IV, V)
                if (systemPoweredOn) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HologramModel.values().forEach { model ->
                            val isSelected = currentHologramModel == model
                            val modelColor = when (model) {
                                HologramModel.JARVIS_ORBITAL -> AlexPrimary
                                HologramModel.QUANTUM_TESSERACT -> Color(0xFFA855F7)
                                HologramModel.NEURAL_CYBER_SPHERE -> Color(0xFF10B981)
                                HologramModel.CHRONOS_SINGULARITY -> Color(0xFFF59E0B)
                                HologramModel.FRACTAL_MERKABA -> Color(0xFF06B6D4)
                            }
                            val shortLabel = when (model) {
                                HologramModel.JARVIS_ORBITAL -> "Mark I"
                                HologramModel.QUANTUM_TESSERACT -> "Mark II"
                                HologramModel.NEURAL_CYBER_SPHERE -> "Mark III"
                                HologramModel.CHRONOS_SINGULARITY -> "Mark IV"
                                HologramModel.FRACTAL_MERKABA -> "Mark V"
                            }
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) modelColor.copy(alpha = 0.22f) else AlexSurface.copy(alpha = 0.6f))
                                    .border(
                                        if (isSelected) 1.2.dp else 0.6.dp,
                                        if (isSelected) modelColor else AlexSurfaceVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setHologramModel(model) }
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = shortLabel,
                                    color = if (isSelected) modelColor else AlexTextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                // 3. Center-Bottom Microphone Pedestal with Animated Audio Waveforms
                if (systemPoweredOn) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Waveform
                        JarvisWaveformVisualizer(state = state, isLeft = true)

                        Spacer(modifier = Modifier.width(12.dp))

                        // Center Futuristic Circular Mic Button
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { onMicClick() }
                                .testTag("mic_button")
                        ) {
                            // Pulsing Outer Radar Circle
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = if (state == AlexState.LISTENING) Color.Red.copy(alpha = 0.4f)
                                    else AlexPrimary.copy(alpha = 0.35f),
                                    radius = (size.minDimension / 2f) * micPulse,
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state == AlexState.LISTENING) Color.Red
                                        else if (state == AlexState.THINKING) Color(0xFFA855F7)
                                        else AlexPrimary
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (state == AlexState.LISTENING) Icons.Default.MicOff else Icons.Default.Mic,
                                    contentDescription = "Voice Input",
                                    tint = AlexBackground,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Right Waveform
                        JarvisWaveformVisualizer(state = state, isLeft = false)
                    }

                    // Live Speech Status
                    if (isSpeechListening || state == AlexState.LISTENING) {
                        Text(
                            text = speechStatus.ifEmpty { "Listening... Speak now (এখন বলুন)" },
                            color = AlexPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    // Quick Voice Command Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            "আবহাওয়া কেমন?" to "Tell me today's weather",
                            "গান বাজাও" to "Play music on YouTube",
                            "সময় কত?" to "What time is it?",
                            "Help me" to "What can you do?"
                        ).forEach { (label, cmd) ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AlexSurfaceVariant.copy(alpha = 0.6f))
                                    .border(1.dp, AlexPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .clickable { viewModel.sendTextCommand(cmd) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(label, color = AlexTextPrimary, fontSize = 9.5.sp)
                            }
                        }
                    }
                }

                // 4. Speech Response Pill (JARVIS Assistant Banner)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = AlexSurface.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, AlexPrimary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = AlexPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = lastAlexMessage ?: "How can I help you today?",
                            color = AlexTextPrimary,
                            fontSize = 11.5.sp,
                            maxLines = 2,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AlexPrimary.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Jarvis Online",
                                color = AlexPrimary,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 5. Transcript Collapsible Drawer (Optional)
                if (showTranscript) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = AlexSurface.copy(alpha = 0.95f)),
                        border = BorderStroke(1.dp, AlexPrimary.copy(alpha = 0.3f))
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(transcript) { (speaker, msg) ->
                                Text(
                                    text = "$speaker: $msg",
                                    color = if (speaker == "Alex") AlexPrimary else AlexTextPrimary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                // 6. Bottom Command Bar & System Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Power On/Off Toggle
                    IconButton(
                        onClick = { viewModel.setGlobalSystemPower(!systemPoweredOn) },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (systemPoweredOn) AlexPrimary.copy(alpha = 0.2f) else AlexSurfaceVariant)
                            .border(1.dp, if (systemPoweredOn) AlexPrimary else AlexTextSecondary, CircleShape)
                            .testTag("power_button")
                    ) {
                        Icon(
                            imageVector = if (systemPoweredOn) Icons.Default.PowerSettingsNew else Icons.Default.PowerOff,
                            contentDescription = "Toggle Power",
                            tint = if (systemPoweredOn) AlexPrimary else AlexTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("Ask Alex or JARVIS...", color = AlexTextSecondary, fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("command_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AlexPrimary,
                            unfocusedBorderColor = AlexSurfaceVariant,
                            focusedTextColor = AlexTextPrimary,
                            unfocusedTextColor = AlexTextPrimary
                        ),
                        shape = RoundedCornerShape(20.dp),
                        singleLine = true,
                        enabled = systemPoweredOn,
                        trailingIcon = {
                            if (textInput.isNotBlank()) {
                                IconButton(onClick = {
                                    if (systemPoweredOn) {
                                        viewModel.sendTextCommand(textInput)
                                        textInput = ""
                                    }
                                }) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = AlexPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Transcript Toggle Button
                    IconButton(
                        onClick = { showTranscript = !showTranscript },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = if (showTranscript) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle Transcript",
                            tint = if (showTranscript) AlexPrimary else AlexTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Interactive Modals & Dialogs
            if (showAppsSheet) {
                AlexAppsDialog(
                    onDismiss = { viewModel.toggleAppsSheet(false) },
                    viewModel = viewModel
                )
            }

            if (showWebSearchSheet) {
                AlexWebSearchDialog(
                    onDismiss = { viewModel.toggleWebSearchSheet(false) },
                    viewModel = viewModel
                )
            }

            if (showRemindersSheet) {
                AlexRemindersDialog(
                    onDismiss = { viewModel.toggleRemindersSheet(false) },
                    viewModel = viewModel
                )
            }

            if (showDiagnosticsSheet) {
                AlexDiagnosticsDialog(
                    onDismiss = { viewModel.toggleDiagnosticsSheet(false) },
                    viewModel = viewModel
                )
            }
        }
    }
}
