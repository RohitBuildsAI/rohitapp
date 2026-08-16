package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AiBadge
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: StudyViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.studentProfile.collectAsState()

    var name by remember(profile) { mutableStateOf(profile.name) }
    var selectedClass by remember(profile) { mutableStateOf(profile.classLevel) }
    var selectedBoard by remember(profile) { mutableStateOf(profile.board) }
    var selectedMedium by remember(profile) { mutableStateOf(profile.medium) }
    var targetPercentage by remember(profile) { mutableIntStateOf(profile.targetPercentage) }
    var dailyGoalMinutes by remember(profile) { mutableIntStateOf(profile.dailyStudyGoalMinutes) }
    var isSaved by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.testTag("profile_screen"),
        topBar = {
            TopAppBar(
                title = { Text("Student Profile & Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            viewModel.updateProfile(
                                name = name,
                                classLevel = selectedClass,
                                board = selectedBoard,
                                medium = selectedMedium,
                                targetPercentage = targetPercentage,
                                dailyGoalMinutes = dailyGoalMinutes
                            )
                            isSaved = true
                        },
                        modifier = Modifier.testTag("save_profile_btn")
                    ) {
                        Text(if (isSaved) "Saved ✓" else "Save", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Avatar & Name Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                isSaved = false
                            },
                            label = { Text("Student Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Academic Curriculum Setup
            item {
                Text(
                    text = "Academic Details",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Class Selection
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Class / Grade", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Class 8", "Class 9", "Class 10", "Class 11", "Class 12").forEach { c ->
                                    FilterChip(
                                        selected = selectedClass == c,
                                        onClick = {
                                            selectedClass = c
                                            isSaved = false
                                        },
                                        label = { Text(c) }
                                    )
                                }
                            }
                        }

                        // Board Selection
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Educational Board", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Karnataka SSLC", "CBSE", "ICSE", "State Board").forEach { b ->
                                    FilterChip(
                                        selected = selectedBoard == b,
                                        onClick = {
                                            selectedBoard = b
                                            isSaved = false
                                        },
                                        label = { Text(b) }
                                    )
                                }
                            }
                        }

                        // Target Score Slider
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Exam Target Score", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                Text("$targetPercentage%", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = targetPercentage.toFloat(),
                                onValueChange = {
                                    targetPercentage = it.toInt()
                                    isSaved = false
                                },
                                valueRange = 60f..100f,
                                steps = 7
                            )
                        }
                    }
                }
            }

            // Premium Plan Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = IndigoContainer)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✨ StudyAI Pro Plan",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IndigoPrimary
                            )
                            Surface(shape = RoundedCornerShape(12.dp), color = AmberTertiary) {
                                Text("ACTIVE", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            }
                        }
                        Text(
                            text = "Unlimited PDF textbook uploads, YouTube lecture transcription, verified PYQs, and spaced repetition flashcards.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
