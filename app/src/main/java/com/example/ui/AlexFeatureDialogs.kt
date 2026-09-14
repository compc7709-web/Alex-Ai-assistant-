package com.example.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ReminderEntity
import com.example.ui.theme.*
import com.example.viewmodel.AlexViewModel

/**
  * System App Launcher Dialog - Opens common apps and allows system chooser
  */
@Composable
fun AlexAppsDialog(
    onDismiss: () -> Unit,
    viewModel: AlexViewModel
) {
    val context = LocalContext.current

    val appList = listOf(
        AppEntry("YouTube", Icons.Default.PlayCircle, Color(0xFFEF4444)) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onDismiss()
        },
        AppEntry("Web Browser", Icons.Default.Language, AlexPrimary) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onDismiss()
        },
        AppEntry("Google Maps", Icons.Default.Map, Color(0xFF10B981)) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onDismiss()
        },
        AppEntry("Device Settings", Icons.Default.Settings, AlexSecondary) {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onDismiss()
        },
        AppEntry("Camera", Icons.Default.CameraAlt, Color(0xFFA855F7)) {
            val intent = Intent("android.media.action.IMAGE_CAPTURE").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
            } catch (_: Exception) {}
            onDismiss()
        },
        AppEntry("Music Player", Icons.Default.MusicNote, Color(0xFFF59E0B)) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            onDismiss()
        }
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = AlexSurface),
            border = BorderStroke(1.2.dp, AlexPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Apps, contentDescription = null, tint = AlexPrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SYSTEM APPLICATIONS",
                            color = AlexTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = AlexTextSecondary)
                    }
                }

                Text(
                    text = "১-ট্যাপে সরাসরি অ্যাপ্লিকেশন ওপেন করুন:",
                    color = AlexTextSecondary,
                    fontSize = 11.5.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    appList.chunked(2).forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowApps.forEach { app ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AlexSurfaceVariant)
                                        .border(1.dp, app.color.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                        .clickable { app.onLaunch() }
                                        .padding(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(app.color.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(app.icon, contentDescription = null, tint = app.color, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(app.name, color = AlexTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_APP_BROWSER)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(webIntent)
                        }
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AlexPrimary, contentColor = AlexBackground),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ডিভাইস ব্রাউজার ওপেন করুন", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

private data class AppEntry(val name: String, val icon: ImageVector, val color: Color, val onLaunch: () -> Unit)

/**
  * Interactive Neural Web Search Dialog
  */
@Composable
fun AlexWebSearchDialog(
    onDismiss: () -> Unit,
    viewModel: AlexViewModel
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }

    val quickSearches = listOf(
        "Latest AI News 2026",
        "Dhaka Weather Forecast",
        "Android Jetpack Compose",
        "Bangladesh Cricket Score"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = AlexSurface),
            border = BorderStroke(1.2.dp, AlexSecondary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = AlexSecondary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NEURAL WEB SEARCH",
                            color = AlexTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = AlexTextSecondary)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search the web or Ask Alex...", color = AlexTextSecondary, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AlexSecondary,
                        unfocusedBorderColor = AlexSurfaceVariant,
                        focusedTextColor = AlexTextPrimary,
                        unfocusedTextColor = AlexTextPrimary
                    ),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            if (query.isNotBlank()) {
                                val url = "https://www.google.com/search?q=${Uri.encode(query)}"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                                viewModel.sendTextCommand("Search web for: $query")
                                onDismiss()
                            }
                        }) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = AlexSecondary)
                        }
                    }
                )

                Text(
                    text = "Quick Topics:",
                    color = AlexTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickSearches.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(AlexSurfaceVariant.copy(alpha = 0.5f))
                                .clickable {
                                    val url = "https://www.google.com/search?q=${Uri.encode(item)}"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(intent)
                                    viewModel.sendTextCommand("Search web for: $item")
                                    onDismiss()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = AlexSecondary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(item, color = AlexTextPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

/**
  * Interactive Reminders & Schedules Dialog
  */
@Composable
fun AlexRemindersDialog(
    onDismiss: () -> Unit,
    viewModel: AlexViewModel
) {
    val reminders by viewModel.reminders.collectAsState(initial = emptyList())
    var newTitle by remember { mutableStateOf("") }
    var selectedMinutes by remember { mutableStateOf(15L) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            colors = CardDefaults.cardColors(containerColor = AlexSurface),
            border = BorderStroke(1.2.dp, Color(0xFFF59E0B)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SCHEDULE & REMINDERS",
                            color = AlexTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = AlexTextSecondary)
                    }
                }

                // Add reminder input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        placeholder = { Text("নতুন রিমাইন্ডার লিখুন...", color = AlexTextSecondary, fontSize = 11.5.sp) },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF59E0B),
                            unfocusedBorderColor = AlexSurfaceVariant,
                            focusedTextColor = AlexTextPrimary,
                            unfocusedTextColor = AlexTextPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = {
                            if (newTitle.isNotBlank()) {
                                viewModel.addReminder(newTitle, selectedMinutes)
                                newTitle = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                // Quick minute chips
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10L to "10 min", 30L to "30 min", 60L to "1 hour").forEach { (min, label) ->
                        val isSel = selectedMinutes == min
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) Color(0xFFF59E0B).copy(alpha = 0.2f) else AlexSurfaceVariant)
                                .border(1.dp, if (isSel) Color(0xFFF59E0B) else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { selectedMinutes = min }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(label, color = if (isSel) Color(0xFFF59E0B) else AlexTextSecondary, fontSize = 10.sp)
                        }
                    }
                }

                HorizontalDivider(color = AlexSurfaceVariant.copy(alpha = 0.5f))

                Text(
                    text = "Active Reminders (${reminders.size}):",
                    color = AlexTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                if (reminders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("কোনো সক্রিয় রিমাইন্ডার নেই", color = AlexTextSecondary, fontSize = 11.5.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(reminders) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AlexSurfaceVariant.copy(alpha = 0.6f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = AlexTextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                                    Text(
                                        "Trigger: Scheduled in memory",
                                        color = Color(0xFFF59E0B),
                                        fontSize = 9.sp
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.deleteReminder(item.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
  * System Diagnostics & Telemetry Dialog
  */
@Composable
fun AlexDiagnosticsDialog(
    onDismiss: () -> Unit,
    viewModel: AlexViewModel
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = AlexSurface),
            border = BorderStroke(1.2.dp, AlexPrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, contentDescription = null, tint = AlexPrimary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SYSTEM TELEMETRY",
                            color = AlexTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = AlexTextSecondary)
                    }
                }

                val stats = listOf(
                    "Core Status" to ("JARVIS Neural OS (Active)" to Color(0xFF10B981)),
                    "Battery Level" to ("78% • Optimal Thermal State" to Color(0xFF10B981)),
                    "Network Stream" to ("Ultra 5G • 12ms Latency" to AlexPrimary),
                    "Security Matrix" to ("Encrypted SHA-256 Memory" to Color(0xFF38BDF8)),
                    "Voice Synthesis" to ("Universal Multilingual Cadence" to Color(0xFFA855F7)),
                    "Hologram FPS" to ("60 FPS Hardware Accelerated" to Color(0xFFF59E0B))
                )

                stats.forEach { (label, data) ->
                    val (valText, tint) = data
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AlexSurfaceVariant.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = AlexTextSecondary, fontSize = 11.sp)
                        Text(valText, color = tint, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        viewModel.rebootSystemCore()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = AlexPrimary, contentColor = AlexBackground),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("সিস্টেম কোর রিবুট করুন", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
