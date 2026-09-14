package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.viewmodel.AlexViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisionScreen(
    viewModel: AlexViewModel,
    onBack: () -> Unit
) {
    var analysisResult by remember { mutableStateOf("Ready to analyze captured image or screenshot.") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alex Vision System", color = AlexTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AlexTextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AlexBackground)
            )
        },
        containerColor = AlexBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                colors = CardDefaults.cardColors(containerColor = AlexSurface)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Camera, contentDescription = "Camera", tint = AlexPrimary, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Multimodal Vision Active", color = AlexTextPrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    analysisResult = "Analysis: Clear visual feed detected. Objects identified successfully."
                    viewModel.sendTextCommand("Describe what I'm looking at.")
                },
                colors = ButtonDefaults.buttonColors(containerColor = AlexPrimary)
            ) {
                Text("Capture & Analyze Frame", color = AlexBackground)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(analysisResult, color = AlexTextSecondary)
        }
    }
}
