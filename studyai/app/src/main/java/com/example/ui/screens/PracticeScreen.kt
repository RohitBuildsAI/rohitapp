package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.example.data.model.DifficultyLevel
import com.example.ui.components.AiBadge
import com.example.ui.components.PyqBadge
import com.example.ui.components.QuestionCardItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    viewModel: StudyViewModel,
    onStartQuiz: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val pyqs by viewModel.allPYQs.collectAsState()
    val documents by viewModel.documents.collectAsState()
    val profile by viewModel.studentProfile.collectAsState()

    var selectedBoard by remember { mutableStateOf("All") }
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    var selectedMarks by remember { mutableIntStateOf(0) } // 0 = All

    val filtered = pyqs.filter { q ->
        (selectedBoard == "All" || q.pyqBoard.equals(selectedBoard, ignoreCase = true)) &&
        (selectedDifficulty == null || q.difficulty == selectedDifficulty) &&
        (selectedMarks == 0 || q.marks == selectedMarks)
    }

    Scaffold(
        modifier = modifier.testTag("practice_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Practice & PYQ Hub",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        )
                        Text(
                            text = "${profile.classLevel} • ${profile.board} Exam Prep",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    AiBadge()
                    Spacer(Modifier.width(12.dp))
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Quick Mock Test Banner
            item {
                Card(
                    onClick = { onStartQuiz(null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "🧪 Instant Chapter Mock Test",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Take a 10-question timed practice test with instant analytics.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        FilledTonalButton(onClick = { onStartQuiz(null) }, shape = RoundedCornerShape(12.dp)) {
                            Text("Start")
                        }
                    }
                }
            }

            // Filters Section
            item {
                Text(
                    text = "Filter Board & Difficulty",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(6.dp))

                // Board Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val boards = listOf("All", "Karnataka SSLC", "CBSE", "ICSE")
                    items(boards) { b ->
                        FilterChip(
                            selected = selectedBoard == b,
                            onClick = { selectedBoard = b },
                            label = { Text(b) }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Difficulty Chips & Marks
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedDifficulty == null,
                        onClick = { selectedDifficulty = null },
                        label = { Text("All Difficulties") }
                    )
                    FilterChip(
                        selected = selectedDifficulty == DifficultyLevel.EASY,
                        onClick = { selectedDifficulty = DifficultyLevel.EASY },
                        label = { Text("Easy") }
                    )
                    FilterChip(
                        selected = selectedDifficulty == DifficultyLevel.MEDIUM,
                        onClick = { selectedDifficulty = DifficultyLevel.MEDIUM },
                        label = { Text("Medium") }
                    )
                    FilterChip(
                        selected = selectedDifficulty == DifficultyLevel.HARD,
                        onClick = { selectedDifficulty = DifficultyLevel.HARD },
                        label = { Text("Hard") }
                    )
                }

                Spacer(Modifier.height(6.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1, 2, 3, 5).forEach { m ->
                        FilterChip(
                            selected = selectedMarks == m,
                            onClick = { selectedMarks = m },
                            label = { Text(if (m == 0) "All Marks" else "$m Marks") }
                        )
                    }
                }
            }

            // Questions list
            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No questions found matching criteria.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filtered) { q ->
                    QuestionCardItem(
                        question = q,
                        onBookmark = { viewModel.toggleBookmarkQuestion(q) },
                        showImportance = true
                    )
                }
            }
        }
    }
}
