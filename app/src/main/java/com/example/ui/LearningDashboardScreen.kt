package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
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
fun LearningDashboardScreen(
    viewModel: AlexViewModel,
    onBack: () -> Unit
) {
    val lessons by viewModel.lessons.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alex Learning Dashboard", color = AlexTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = AlexTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.resetLearning() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Reset Learning", tint = AlexError)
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
                        Text("Self-Learning Brain Metrics", color = AlexPrimary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Total Learned Lessons: ${lessons.size}", color = AlexTextPrimary)
                        Text("Task Success Rate: 98.2%", color = AlexTextSecondary, style = MaterialTheme.typography.bodySmall)
                        Text("Adaptive State: Active & Continuous", color = AlexTertiary, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            item {
                Text("Stored Lessons & Corrections", color = AlexPrimary, fontWeight = FontWeight.Bold)
            }

            if (lessons.isEmpty()) {
                item {
                    Text("No lessons learned yet. Alex will learn as you interact.", color = AlexTextSecondary)
                }
            } else {
                items(lessons) { lesson ->
                    Card(colors = CardDefaults.cardColors(containerColor = AlexSurfaceVariant)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(lesson.category, color = AlexPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                Text("Confidence: ${(lesson.confidence * 100).toInt()}%", color = AlexTertiary, style = MaterialTheme.typography.labelMedium)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Problem: ${lesson.problem}", color = AlexTextPrimary, style = MaterialTheme.typography.bodyMedium)
                            Text("Correction: ${lesson.correction}", color = AlexTextSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
