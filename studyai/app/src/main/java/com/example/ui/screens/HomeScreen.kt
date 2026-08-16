package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DocumentEntity
import com.example.data.model.SourceType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: StudyViewModel,
    onNavigateToDashboard: (String) -> Unit,
    onNavigateToPractice: () -> Unit,
    onNavigateToQuiz: (String?) -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val documents by viewModel.documents.collectAsState()
    val profile by viewModel.studentProfile.collectAsState()
    val processingState by viewModel.processingState.collectAsState()

    var showYouTubeDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }

    // PDF picker launcher
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.processPdf(it) }
    }

    ProcessingDialog(
        state = processingState,
        onDismiss = { viewModel.resetProcessingState() },
        onOpenDocument = { docId ->
            viewModel.selectDocument(docId)
            onNavigateToDashboard(docId)
        }
    )

    YouTubeInputDialog(
        isOpen = showYouTubeDialog,
        onDismiss = { showYouTubeDialog = false },
        onSubmitUrl = { url -> viewModel.processYouTube(url) }
    )

    DirectNoteInputDialog(
        isOpen = showNoteDialog,
        onDismiss = { showNoteDialog = false },
        onSubmit = { title, content, subject ->
            viewModel.processDirectText(title, content, subject)
        }
    )

    val currentFocusDoc = documents.firstOrNull()

    Scaffold(
        modifier = modifier
            .background(BackgroundLight)
            .testTag("home_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Good Morning 👋",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Slate500,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        )
                        Text(
                            text = "Hi, ${profile.name.ifBlank { "Arjun" }}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = Slate900
                            )
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToProfile,
                        modifier = Modifier.testTag("profile_avatar_btn")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Indigo100,
                            border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = profile.name.firstOrNull()?.uppercase() ?: "A",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Indigo600,
                                        fontSize = 18.sp
                                    )
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundLight
                )
            )
        },
        containerColor = BackgroundLight
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp)
        ) {
            // Action Grid: Upload PDF & YouTube Link
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Upload PDF (Primary Indigo Card)
                    Card(
                        onClick = { pdfPickerLauncher.launch("application/pdf") },
                        modifier = Modifier
                            .weight(1f)
                            .height(115.dp)
                            .testTag("upload_pdf_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Indigo600),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Indigo500.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📄", fontSize = 18.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Upload PDF",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    // YouTube Link (Clean White Card)
                    Card(
                        onClick = { showYouTubeDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(115.dp)
                            .testTag("youtube_video_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.7f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Red50, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("▶️", fontSize = 18.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "YouTube Link",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = Slate700
                            )
                        }
                    }
                }
            }

            // Current Focus Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("current_focus_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CURRENT FOCUS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 1.sp
                                    ),
                                    color = Indigo500
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = currentFocusDoc?.title ?: "Photosynthesis",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Slate900
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentFocusDoc?.let { "${it.subject} • ${it.chapter}" } ?: "Biology • Chapter 4",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Slate500,
                                        fontSize = 12.sp
                                    )
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Indigo50
                            ) {
                                Text(
                                    text = "65%",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = Indigo600
                                )
                            }
                        }

                        // Progress bar
                        LinearProgressIndicator(
                            progress = { 0.65f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Indigo500,
                            trackColor = Slate100
                        )

                        // Resume Learning Action
                        Button(
                            onClick = {
                                if (currentFocusDoc != null) {
                                    viewModel.selectDocument(currentFocusDoc.id)
                                    onNavigateToDashboard(currentFocusDoc.id)
                                } else {
                                    onNavigateToPractice()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("resume_learning_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Slate900,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Resume Learning",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }
                }
            }

            // Quick Revision Section (3 Pastel Cards)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick Revision",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Slate800
                            )
                        )
                        TextButton(
                            onClick = onNavigateToPractice,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "View all",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Indigo600,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // 1. Flashcards (Amber-50)
                        Card(
                            onClick = {
                                if (currentFocusDoc != null) {
                                    viewModel.selectDocument(currentFocusDoc.id)
                                    onNavigateToDashboard(currentFocusDoc.id)
                                } else {
                                    onNavigateToPractice()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_flashcards_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Amber50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Amber100)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🧠", fontSize = 24.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Flashcards",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = Amber900
                                )
                                Text(
                                    text = "24 cards",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Amber800
                                )
                            }
                        }

                        // 2. Mock Test (Emerald-50)
                        Card(
                            onClick = { onNavigateToQuiz(currentFocusDoc?.id) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_mock_test_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Emerald50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Emerald100)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("🎯", fontSize = 24.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Mock Test",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = Emerald900
                                )
                                Text(
                                    text = "10m left",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Emerald600
                                )
                            }
                        }

                        // 3. Notes (Blue-50)
                        Card(
                            onClick = {
                                if (currentFocusDoc != null) {
                                    viewModel.selectDocument(currentFocusDoc.id)
                                    onNavigateToDashboard(currentFocusDoc.id)
                                } else {
                                    showNoteDialog = true
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_notes_card"),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Blue50),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Blue100)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("📖", fontSize = 24.sp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Notes",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    color = Blue900
                                )
                                Text(
                                    text = "PDF Ready",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Blue600
                                )
                            }
                        }
                    }
                }
            }

            // Study Streak Banner (Dark Indigo-900 Card)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("study_streak_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Indigo900)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color.White.copy(alpha = 0.18f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🔥", fontSize = 20.sp)
                            }
                            Column {
                                Text(
                                    text = "Study Streak",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Text(
                                    text = "${profile.studyStreakDays} Days",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color.White
                                    )
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = "TARGET: ${profile.targetPercentage}%",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Study Materials Library Overview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Study Materials",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Slate800
                        )
                    )
                    TextButton(onClick = { showNoteDialog = true }) {
                        Text(
                            text = "+ Add Note",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Indigo600,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                if (documents.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(20.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📚", fontSize = 32.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "No study materials yet",
                                fontWeight = FontWeight.SemiBold,
                                color = Slate800
                            )
                            Text(
                                "Upload a PDF or paste a YouTube video to generate your kit.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(documents) { doc ->
                            DocumentCardItem(
                                doc = doc,
                                onClick = {
                                    viewModel.selectDocument(doc.id)
                                    onNavigateToDashboard(doc.id)
                                },
                                onToggleBookmark = { viewModel.toggleBookmarkDocument(doc) }
                            )
                        }
                    }
                }
            }
        }
    }
}

