package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.viewmodel.AlexViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugScreen(
    viewModel: AlexViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Developer Debug Panel", color = AlexTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AlexTextPrimary)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = AlexSurface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Live Session State", color = AlexPrimary, fontWeight = FontWeight.Bold)
                        Text("Current State: $state", color = AlexTextPrimary)
                        Text("Latency: ~45ms", color = AlexTextSecondary, style = MaterialTheme.typography.bodySmall)
                        Text("Audio Sample Rate: 16kHz PCM16 / 24kHz Output", color = AlexTextSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = AlexSurface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Connected Tools Registry", color = AlexPrimary, fontWeight = FontWeight.Bold)
                        Text("• openWebsite (Safe)\n• searchWeb (Safe)\n• getCurrentTime (Safe)\n• calculate (Safe)\n• createReminder (Confirmation)\n• getWeather (Safe)\n• translateText (Safe)\n• openApp (Confirmation)", color = AlexTextPrimary)
                    }
                }
            }
        }
    }
}
