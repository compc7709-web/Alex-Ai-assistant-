package com.example.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.*
import com.example.viewmodel.AlexState
import com.example.viewmodel.AlexViewModel
import com.example.viewmodel.HologramModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AlexViewModel,
    onBack: () -> Unit,
    onOpenLearning: () -> Unit
) {
    val context = LocalContext.current

    // Global System Power
    val globalSystemPower by viewModel.globalSystemPower.collectAsState()

    // Hologram & Display States
    val currentHologramModel by viewModel.hologramModel.collectAsState()
    var expandedSetupModel by remember { mutableStateOf<HologramModel?>(null) }
    val showHudPanels by viewModel.showHudPanels.collectAsState()
    val particleSwarm by viewModel.particleSwarm.collectAsState()
    val fpsMode60 by viewModel.fpsMode60.collectAsState()

    // Login & AI Authentication States
    val userEmail by viewModel.userEmail.collectAsState()
    val aiAuthLoggedIn by viewModel.aiAuthLoggedIn.collectAsState()
    val aiSessionEncryption by viewModel.aiSessionEncryption.collectAsState()
    val aiAutoLogoutInactive by viewModel.aiAutoLogoutInactive.collectAsState()
    val outlookEmail by viewModel.outlookEmail.collectAsState()
    val isOutlookConnected by viewModel.isOutlookConnected.collectAsState()
    val isBiometricLock by viewModel.isBiometricLock.collectAsState()
    val isCloudSync by viewModel.isCloudSync.collectAsState()

    // Voice to Voice States
    val currentLang by viewModel.currentLanguage.collectAsState()
    val voiceModeContinuous by viewModel.voiceModeContinuous.collectAsState()
    val wakeWordEnabled by viewModel.wakeWordEnabled.collectAsState()
    val noiseSuppression by viewModel.noiseSuppression.collectAsState()
    val autoLangDetect by viewModel.autoLangDetect.collectAsState()
    val voicePersona by viewModel.voicePersona.collectAsState()
    val voiceVolumeBoost by viewModel.voiceVolumeBoost.collectAsState()

    // Phone Hardware States
    val phoneBluetooth by viewModel.phoneBluetooth.collectAsState()
    val phoneWifi by viewModel.phoneWifi.collectAsState()
    val phoneDnd by viewModel.phoneDnd.collectAsState()
    val phoneTorch by viewModel.phoneTorch.collectAsState()
    val phoneAutoLauncher by viewModel.phoneAutoLauncher.collectAsState()

    // Android Runtime Permissions Status Checker
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Permission Launchers
    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicPermission = isGranted
        viewModel.updateHardwarePermissionState("record_audio", isGranted)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        viewModel.updateHardwarePermissionState("camera", isGranted)
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasLocationPermission = isGranted
        viewModel.updateHardwarePermissionState("location", isGranted)
    }

    var editingOutlook by remember { mutableStateOf(false) }
    var outlookInput by remember(outlookEmail) { mutableStateOf(outlookEmail) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "A TO Z SYSTEM CONTROL",
                                color = AlexTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (globalSystemPower) AlexPrimary.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (globalSystemPower) "ONLINE" else "STANDBY",
                                    color = if (globalSystemPower) AlexPrimary else Color.Red,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(
                            text = "Dashboard Matrix • Voice • Auth • Power • Hardware",
                            color = AlexPrimary,
                            fontSize = 10.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AlexTextPrimary)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.rebootSystemCore() },
                        modifier = Modifier.testTag("reboot_button")
                    ) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Reboot Core", tint = AlexPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AlexBackground)
            )
        },
        containerColor = AlexBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // =========================================================================
            // 0. QUICK TELEMETRY SUMMARY STATUS BAR
            // =========================================================================
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AlexSurface),
                    border = BorderStroke(1.dp, if (globalSystemPower) AlexPrimary.copy(alpha = 0.4f) else Color.Red.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelemetryBadge(label = "POWER", value = if (globalSystemPower) "100%" else "OFF", color = if (globalSystemPower) Color(0xFF10B981) else Color.Red)
                        TelemetryBadge(label = "VOICE", value = if (voiceModeContinuous) "DUPLEX" else "PTT", color = AlexPrimary)
                        TelemetryBadge(label = "AUTH", value = if (aiAuthLoggedIn) "VERIFIED" else "GUEST", color = Color(0xFF38BDF8))
                        TelemetryBadge(label = "PERMS", value = if (hasMicPermission && hasCameraPermission) "ALL PASS" else "CHECK", color = Color(0xFFF59E0B))
                    }
                }
            }

            // =========================================================================
            // 1. GLOBAL SYSTEM POWER (ON / OFF) MASTER DASHBOARD
            // =========================================================================
            item {
                SectionHeader(
                    title = "1. GLOBAL SYSTEM POWER (ON / OFF)",
                    subtitle = "মাস্টার সিস্টেম পাওয়ার ও কেন্দ্রীয় সাবসিস্টেম কন্ট্রোল",
                    icon = Icons.Default.PowerSettingsNew,
                    accentColor = if (globalSystemPower) AlexPrimary else Color.Red
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (globalSystemPower) AlexSurface else Color(0xFF1F1116)
                    ),
                    border = BorderStroke(
                        1.5.dp,
                        if (globalSystemPower) AlexPrimary.copy(alpha = 0.6f) else Color.Red.copy(alpha = 0.7f)
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Big Master Switch Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (globalSystemPower) AlexPrimary.copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.15f)
                                    )
                                    .border(
                                        1.5.dp,
                                        if (globalSystemPower) AlexPrimary else Color.Red,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (globalSystemPower) Icons.Default.Bolt else Icons.Default.PowerOff,
                                    contentDescription = null,
                                    tint = if (globalSystemPower) AlexPrimary else Color.Red,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (globalSystemPower) "MASTER POWER: ONLINE" else "MASTER POWER: STANDBY",
                                    color = if (globalSystemPower) AlexPrimary else Color.Red,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = if (globalSystemPower)
                                        "All JARVIS neural networks, 3D hologram and sensors active."
                                    else
                                        "System dormant. Voice audio and 3D rendering offline.",
                                    color = AlexTextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }

                            Switch(
                                checked = globalSystemPower,
                                onCheckedChange = { viewModel.setGlobalSystemPower(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = AlexPrimary,
                                    checkedTrackColor = AlexPrimary.copy(alpha = 0.4f),
                                    uncheckedThumbColor = Color.Red,
                                    uncheckedTrackColor = Color.Red.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier.testTag("master_power_toggle")
                            )
                        }

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        // Subsystems Power Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { viewModel.rebootSystemCore() },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AlexPrimary),
                                border = BorderStroke(1.dp, AlexPrimary.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reboot Core", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { viewModel.setGlobalSystemPower(!globalSystemPower) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (globalSystemPower) Color.Red.copy(alpha = 0.8f) else Color(0xFF10B981)
                                )
                            ) {
                                Icon(
                                    if (globalSystemPower) Icons.Default.PowerSettingsNew else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (globalSystemPower) "Kill Switch" else "Power On", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // 2. VOICE TO VOICE SYSTEM CONTROL
            // =========================================================================
            item {
                SectionHeader(
                    title = "2. VOICE TO VOICE SYSTEM CONTROL",
                    subtitle = "ভয়েস-টু-ভয়েস অডিও স্ট্রিম, ডুয়াল চ্যানেল ও স্পিচ ক্যাডেন্স",
                    icon = Icons.Default.GraphicEq,
                    accentColor = Color(0xFF10B981)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = AlexSurface),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ControlSwitchRow(
                            title = "Continuous Voice-to-Voice Stream",
                            subtitle = if (voiceModeContinuous) "Full-duplex live streaming active" else "Push-to-Talk (PTT) mode only",
                            checked = voiceModeContinuous,
                            onCheckedChange = { viewModel.setVoiceModeContinuous(it) },
                            icon = Icons.Default.Mic,
                            accent = Color(0xFF10B981)
                        )
                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))
                        ControlSwitchRow(
                            title = "Wake Word Trigger ('Hey Alex' / 'Hey Jarvis')",
                            subtitle = "Background acoustic listener for hands-free command trigger",
                            checked = wakeWordEnabled,
                            onCheckedChange = { viewModel.setWakeWord(it) },
                            icon = Icons.Default.Hearing,
                            accent = Color(0xFF10B981)
                        )
                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))
                        ControlSwitchRow(
                            title = "Acoustic Echo Cancellation & Noise Gate",
                            subtitle = "Filters out speaker echo and background ambient clutter",
                            checked = noiseSuppression,
                            onCheckedChange = { viewModel.setNoiseSuppression(it) },
                            icon = Icons.Default.SurroundSound,
                            accent = Color(0xFF10B981)
                        )
                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))
                        ControlSwitchRow(
                            title = "Automatic Multilingual Language Switching",
                            subtitle = "Seamless real-time switching between Bengali (বাংলা) & English",
                            checked = autoLangDetect,
                            onCheckedChange = { viewModel.setAutoLangDetect(it) },
                            icon = Icons.Default.Translate,
                            accent = Color(0xFF10B981)
                        )
                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))
                        ControlSwitchRow(
                            title = "Neural Audio Volume & Cadence Boost",
                            subtitle = "Boost clarity and frequency dynamic range for speech synthesis",
                            checked = voiceVolumeBoost,
                            onCheckedChange = { viewModel.setVoiceVolumeBoost(it) },
                            icon = Icons.Default.VolumeUp,
                            accent = Color(0xFF10B981)
                        )

                        HorizontalDivider(color = AlexSurfaceVariant)

                        // Voice Persona Selector
                        Text("AI Voice Persona & Cadence:", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        val personas = listOf(
                            "JARVIS (British Neural)",
                            "ALEX (Cyber Female)",
                            "BALUCHAR (Warm Bengali)"
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            personas.forEach { persona ->
                                val isSelected = voicePersona == persona
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFF10B981).copy(alpha = 0.18f) else AlexSurfaceVariant.copy(alpha = 0.3f))
                                        .border(1.dp, if (isSelected) Color(0xFF10B981) else Color.Transparent, RoundedCornerShape(8.dp))
                                        .clickable { viewModel.setVoicePersona(persona) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = persona,
                                        color = if (isSelected) Color(0xFF10B981) else AlexTextPrimary,
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (isSelected) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // =========================================================================
            // 3. AI AUTHENTICATION & SYSTEM LOGIN
            // =========================================================================
            item {
                SectionHeader(
                    title = "3. AI AUTHENTICATION & SYSTEM LOGIN",
                    subtitle = "এআই বায়োমেট্রিক লগইন, আউটলুক সিঙ্ক ও সেশন সিকিউরিটি",
                    icon = Icons.Default.Security,
                    accentColor = Color(0xFF38BDF8)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = AlexSurface),
                    border = BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Master Profile & Login Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0284C7).copy(alpha = 0.2f))
                                    .border(1.dp, Color(0xFF38BDF8), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Primary Master Identity", color = AlexTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(userEmail, color = Color(0xFF38BDF8), fontSize = 11.sp)
                            }
                            Switch(
                                checked = aiAuthLoggedIn,
                                onCheckedChange = { viewModel.toggleAiAuthLogin(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF38BDF8),
                                    checkedTrackColor = Color(0xFF38BDF8).copy(alpha = 0.3f)
                                )
                            )
                        }

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        // Microsoft Outlook Integration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0078D4).copy(alpha = 0.2f))
                                    .border(1.dp, Color(0xFF0078D4), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF0078D4), modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Microsoft Outlook Sync", color = AlexTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    if (isOutlookConnected) "Connected: $outlookEmail" else "Outlook mail & calendar sync off",
                                    color = if (isOutlookConnected) Color(0xFF10B981) else AlexTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = isOutlookConnected,
                                onCheckedChange = { connected ->
                                    if (connected) {
                                        editingOutlook = true
                                    } else {
                                        viewModel.toggleOutlookSync(false)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0078D4))
                            )
                        }

                        // Outlook Input Field if editing or connected
                        if (editingOutlook || isOutlookConnected) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AlexSurfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Outlook Account Email:", color = AlexTextSecondary, fontSize = 10.sp)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = outlookInput,
                                        onValueChange = { outlookInput = it },
                                        placeholder = { Text("username@outlook.com", fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF0078D4),
                                            unfocusedBorderColor = AlexSurfaceVariant,
                                            focusedTextColor = AlexTextPrimary,
                                            unfocusedTextColor = AlexTextPrimary
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            viewModel.toggleOutlookSync(true, outlookInput)
                                            editingOutlook = false
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078D4))
                                    ) {
                                        Text("Save", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        ControlSwitchRow(
                            title = "Biometric & Neural PIN Authentication",
                            subtitle = "Require fingerprint/face auth to run critical tool commands",
                            checked = isBiometricLock,
                            onCheckedChange = { viewModel.toggleBiometric(it) },
                            icon = Icons.Default.Fingerprint,
                            accent = Color(0xFF38BDF8)
                        )
                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))
                        ControlSwitchRow(
                            title = "End-to-End Quantum AI Session Encryption",
                            subtitle = "Encrypt all audio transcripts and tool parameters locally",
                            checked = aiSessionEncryption,
                            onCheckedChange = { viewModel.setAiSessionEncryption(it) },
                            icon = Icons.Default.Lock,
                            accent = Color(0xFF38BDF8)
                        )
                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))
                        ControlSwitchRow(
                            title = "Continuous Cloud Memory Sync",
                            subtitle = "Persist user memory patterns across AI Studio sessions",
                            checked = isCloudSync,
                            onCheckedChange = { viewModel.toggleCloudSync(it) },
                            icon = Icons.Default.CloudSync,
                            accent = Color(0xFF38BDF8)
                        )
                    }
                }
            }

            // =========================================================================
            // 4. DEVICE-SPECIFIC HARDWARE PERMISSION MANAGEMENT
            // =========================================================================
            item {
                SectionHeader(
                    title = "4. DEVICE HARDWARE PERMISSION MANAGEMENT",
                    subtitle = "অ্যান্ড্রয়েড সিস্টেম হার্ডওয়্যার পারমিশন ও রেডিও গেটওয়ে",
                    icon = Icons.Default.SettingsApplications,
                    accentColor = Color(0xFFF59E0B)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = AlexSurface),
                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // 1. Microphone Permission
                        HardwarePermissionRow(
                            title = "Microphone Sensor (RECORD_AUDIO)",
                            subtitle = "Required for live voice-to-voice streaming",
                            isGranted = hasMicPermission,
                            icon = Icons.Default.Mic,
                            onRequest = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                        )

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        // 2. Camera Permission
                        HardwarePermissionRow(
                            title = "Camera Vision Sensor (CAMERA)",
                            subtitle = "Required for live real-time computer vision analysis",
                            isGranted = hasCameraPermission,
                            icon = Icons.Default.Videocam,
                            onRequest = { cameraLauncher.launch(Manifest.permission.CAMERA) }
                        )

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        // 3. Location Permission
                        HardwarePermissionRow(
                            title = "GPS Geolocation (ACCESS_FINE_LOCATION)",
                            subtitle = "Required for localized weather & telemetry data",
                            isGranted = hasLocationPermission,
                            icon = Icons.Default.LocationOn,
                            onRequest = { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
                        )

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        // 4. Flashlight / Torch
                        ControlSwitchRow(
                            title = "Device LED Torch / Flashlight",
                            subtitle = "Hardware camera flashlight on/off toggle",
                            checked = phoneTorch,
                            onCheckedChange = { viewModel.setPhoneTorch(it) },
                            icon = Icons.Default.FlashlightOn,
                            accent = Color(0xFFF59E0B)
                        )

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        // 5. Bluetooth Radio
                        ControlSwitchRow(
                            title = "Phone Bluetooth Peripherals",
                            subtitle = "Audio headsets and wireless smart accessories",
                            checked = phoneBluetooth,
                            onCheckedChange = { viewModel.setPhoneBluetooth(it) },
                            icon = Icons.Default.Bluetooth,
                            accent = Color(0xFFF59E0B)
                        )

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        // 6. Wi-Fi & 5G Telemetry
                        ControlSwitchRow(
                            title = "High-Speed Wi-Fi & 5G Telemetry",
                            subtitle = "Live data downlink for Gemini streaming API",
                            checked = phoneWifi,
                            onCheckedChange = { viewModel.setPhoneWifi(it) },
                            icon = Icons.Default.Wifi,
                            accent = Color(0xFFF59E0B)
                        )

                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                        // 7. Do Not Disturb
                        ControlSwitchRow(
                            title = "Do Not Disturb (DND) Silent Shield",
                            subtitle = "Mute phone rings and non-critical system alerts",
                            checked = phoneDnd,
                            onCheckedChange = { viewModel.setPhoneDnd(it) },
                            icon = Icons.Default.DoNotDisturbOn,
                            accent = Color(0xFFF59E0B)
                        )

                        HorizontalDivider(color = AlexSurfaceVariant)

                        // Open OS App Settings Button
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B).copy(alpha = 0.15f)),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Android OS App Permission Settings", color = Color(0xFFF59E0B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // =========================================================================
            // 5. A TO Z DISPLAY & 3D HOLOGRAM MATRIX
            // =========================================================================
            item {
                SectionHeader(
                    title = "5. DISPLAY & 3D HOLOGRAM MATRIX",
                    subtitle = "থ্রিডি মডেল সিস্টেম ও ভিজ্যুয়াল রেন্ডারিং আর্কিটেকচার",
                    icon = Icons.Default.ViewInAr,
                    accentColor = AlexPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3D Models Selection with Dedicated Line-by-Line Setup
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HologramModel.values().forEach { model ->
                        val isSelected = currentHologramModel == model
                        val isExpanded = expandedSetupModel == model
                        val modelAccent = when (model) {
                            HologramModel.JARVIS_ORBITAL -> AlexPrimary
                            HologramModel.QUANTUM_TESSERACT -> Color(0xFFA855F7)
                            HologramModel.NEURAL_CYBER_SPHERE -> Color(0xFF10B981)
                            HologramModel.CHRONOS_SINGULARITY -> Color(0xFFF59E0B)
                            HologramModel.FRACTAL_MERKABA -> Color(0xFF06B6D4)
                        }
                        val bengaliSummary = when (model) {
                            HologramModel.JARVIS_ORBITAL -> "প্ল্যানেটারি গিম্বল রিং ও ৩ডি ওয়্যারফ্রেম আর্থ প্রজেকশন"
                            HologramModel.QUANTUM_TESSERACT -> "৪-স্পেস হাইপারকিউব ও মোবিয়াস ইনফিনিটি ল্যাটিস"
                            HologramModel.NEURAL_CYBER_SPHERE -> "জিওডেসিক পালসার, ডিএনএ ডাবল হেলিক্স ও সাইন্যাপটিক নোডস"
                            HologramModel.CHRONOS_SINGULARITY -> "ইভেন্ট হরাইজন, রিলেটিভিস্টিক প্লাজমা জেট ও অ্যাক্রিশন ডিস্ক"
                            HologramModel.FRACTAL_MERKABA -> "ইন্টারলকিং স্টার টেট্রাহেড্রন, মার্কাভা ক্রিস্টাল ও প্রিজম লেজার"
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) AlexSurface.copy(alpha = 0.95f) else AlexSurface.copy(alpha = 0.6f)
                            ),
                            border = BorderStroke(
                                if (isSelected) 1.6.dp else 0.8.dp,
                                if (isSelected) modelAccent else AlexSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                // Top Line: Radio + Model Title + Badge + Status
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.setHologramModel(model) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, if (isSelected) modelAccent else AlexTextSecondary, CircleShape)
                                            .padding(3.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(modelAccent)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = model.title,
                                                color = AlexTextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.5.sp
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(modelAccent.copy(alpha = 0.2f))
                                                    .border(0.5.dp, modelAccent, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = model.badge,
                                                    color = modelAccent,
                                                    fontSize = 8.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = bengaliSummary,
                                            color = modelAccent,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    // Active State Tag
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) modelAccent.copy(alpha = 0.2f) else AlexSurfaceVariant.copy(alpha = 0.4f))
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (isSelected) "✓ সক্রিয়" else "স্ট্যান্ডবাই",
                                            color = if (isSelected) modelAccent else AlexTextSecondary,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Technical Subtitle
                                Text(
                                    text = model.subtitle,
                                    color = AlexTextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.padding(start = 30.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Line-by-Line Setup Action Buttons Row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 30.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Button 1: Launch directly to front display
                                    Button(
                                        onClick = {
                                            viewModel.setHologramModel(model)
                                            if (!globalSystemPower) {
                                                viewModel.setGlobalSystemPower(true)
                                            }
                                            onBack()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSelected) modelAccent else modelAccent.copy(alpha = 0.25f),
                                            contentColor = if (isSelected) Color.Black else modelAccent
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = "সরাসরি সামনে আনুন",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "সরাসরি সামনে আনুন",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Button 2: Setup & Preview Toggle
                                    OutlinedButton(
                                        onClick = {
                                            expandedSetupModel = if (isExpanded) null else model
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = AlexTextPrimary
                                        ),
                                        border = BorderStroke(1.dp, if (isExpanded) modelAccent else AlexSurfaceVariant),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.Tune,
                                            contentDescription = "সেটআপ",
                                            modifier = Modifier.size(14.dp),
                                            tint = if (isExpanded) modelAccent else AlexTextSecondary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isExpanded) "বন্ধ করুন" else "সেটআপ",
                                            fontSize = 11.sp,
                                            color = if (isExpanded) modelAccent else AlexTextPrimary
                                        )
                                    }
                                }

                                // In-Line Setup & Live Preview Console (when expanded for this line)
                                AnimatedVisibility(visible = isExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 10.dp, start = 8.dp, end = 8.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(AlexBackground.copy(alpha = 0.75f))
                                            .border(1.dp, modelAccent.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                            .padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${model.title} • লাইভ থ্রিডি প্রিভিউ ও সেটআপ",
                                            color = modelAccent,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Mini 3D Holographic Rendering Container
                                        Box(
                                            modifier = Modifier
                                                .size(130.dp)
                                                .clip(CircleShape)
                                                .background(AlexSurface.copy(alpha = 0.8f))
                                                .border(1.5.dp, Brush.radialGradient(listOf(modelAccent, Color.Transparent)), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            HolographicCoreView(
                                                state = AlexState.SPEAKING,
                                                isSystemOn = true,
                                                model = model,
                                                modifier = Modifier.size(125.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Hologram Specs Matrix
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("প্রজেকশন", color = AlexTextSecondary, fontSize = 9.5.sp)
                                                Text("3D Native", color = AlexTextPrimary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("ফ্রেমরেট", color = AlexTextSecondary, fontSize = 9.5.sp)
                                                Text("60 FPS", color = modelAccent, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("রেজোলিউশন", color = AlexTextSecondary, fontSize = 9.5.sp)
                                                Text("HD Matrix", color = AlexTextPrimary, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        // Setup Apply & Launch Button
                                        Button(
                                            onClick = {
                                                viewModel.setHologramModel(model)
                                                if (!globalSystemPower) {
                                                    viewModel.setGlobalSystemPower(true)
                                                }
                                                onBack()
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = modelAccent, contentColor = Color.Black),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "এই মডেলটি সিলেক্ট করে সরাসরি সামনে যান",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Display Options
                Card(
                    colors = CardDefaults.cardColors(containerColor = AlexSurface),
                    border = BorderStroke(1.dp, AlexSurfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ControlSwitchRow(
                            title = "Holographic HUD Panels",
                            subtitle = "Show telemetry, diagnostics & shortcut panels on screen",
                            checked = showHudPanels,
                            onCheckedChange = { viewModel.toggleHudPanels(it) },
                            icon = Icons.Default.Dashboard,
                            accent = AlexPrimary
                        )
                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))
                        ControlSwitchRow(
                            title = "Volumetric Particle Swarm",
                            subtitle = "80+ 3D particles orbiting around the core avatar",
                            checked = particleSwarm,
                            onCheckedChange = { viewModel.toggleParticleSwarm(it) },
                            icon = Icons.Default.Grain,
                            accent = AlexPrimary
                        )
                        HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))
                        ControlSwitchRow(
                            title = "60 FPS Ultra Smoothing",
                            subtitle = "Hardware-accelerated continuous rotational smoothing",
                            checked = fpsMode60,
                            onCheckedChange = { viewModel.toggleFps60(it) },
                            icon = Icons.Default.Speed,
                            accent = AlexPrimary
                        )
                    }
                }
            }

            // =========================================================================
            // 6. NEURAL MEMORY & SYSTEM ABOUT
            // =========================================================================
            item {
                SectionHeader(
                    title = "6. NEURAL MEMORY & SYSTEM ABOUT",
                    subtitle = "সেলফ-লার্নিং ব্রেন ও সিস্টেম ইনফরমেশন",
                    icon = Icons.Default.Psychology,
                    accentColor = Color(0xFFA855F7)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = AlexSurface),
                    onClick = onOpenLearning,
                    border = BorderStroke(1.dp, Color(0xFFA855F7).copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFA855F7).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFFA855F7), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Alex Self-Learning Neural Brain", color = AlexTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("View learned behavioral strategies, adaptivity scores & confidence matrix.", color = AlexTextSecondary, fontSize = 11.sp)
                        }
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = AlexTextSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = AlexSurface),
                    border = BorderStroke(1.dp, AlexSurfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Alex AI Assistant • Baluchar JARVIS Matrix v1.4", color = AlexTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "A to Z System Control Engine • Full-duplex Voice-to-Voice AI • AI Authentication & Outlook Sync • Global Power Management • Hardware Permission Gateway.",
                            color = AlexTextSecondary,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.18f))
                .border(1.dp, accentColor.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                letterSpacing = 1.sp
            )
            Text(
                text = subtitle,
                color = AlexTextSecondary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun TelemetryBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = AlexTextSecondary, fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(color.copy(alpha = 0.15f))
                .border(0.5.dp, color.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(text = value, color = color, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
private fun ControlSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    accent: Color = AlexPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (checked) accent else AlexTextSecondary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = AlexTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(subtitle, color = AlexTextSecondary, fontSize = 10.5.sp, lineHeight = 14.sp)
        }
        Spacer(modifier = Modifier.width(6.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = accent,
                checkedTrackColor = accent.copy(alpha = 0.3f),
                uncheckedThumbColor = AlexTextSecondary,
                uncheckedTrackColor = AlexSurfaceVariant
            )
        )
    }
}

@Composable
private fun HardwarePermissionRow(
    title: String,
    subtitle: String,
    isGranted: Boolean,
    icon: ImageVector,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onRequest() }
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isGranted) Color(0xFF10B981) else Color(0xFFF59E0B),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, color = AlexTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isGranted) Color(0xFF10B981).copy(alpha = 0.2f) else Color(0xFFF59E0B).copy(alpha = 0.2f))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (isGranted) "GRANTED" else "DENIED",
                        color = if (isGranted) Color(0xFF10B981) else Color(0xFFF59E0B),
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(subtitle, color = AlexTextSecondary, fontSize = 10.5.sp, lineHeight = 14.sp)
        }
        Spacer(modifier = Modifier.width(6.dp))
        if (!isGranted) {
            Button(
                onClick = onRequest,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                modifier = Modifier.height(30.dp)
            ) {
                Text("Grant", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Icon(Icons.Default.CheckCircle, contentDescription = "Granted", tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
        }
    }
}
