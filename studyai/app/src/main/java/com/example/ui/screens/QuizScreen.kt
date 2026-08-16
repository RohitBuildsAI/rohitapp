package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: StudyViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quizState by viewModel.activeQuiz.collectAsState()

    val state = quizState
    if (state == null || state.questions.isEmpty()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mock Test") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Text("No quiz questions loaded", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = { viewModel.startQuiz() }) {
                        Text("Start Demo Quiz")
                    }
                }
            }
        }
        return
    }

    if (state.isCompleted && state.quizResult != null) {
        // Show Scorecard Screen
        QuizScorecardView(
            result = state.quizResult,
            onRetake = { viewModel.startQuiz(state.documentId) },
            onExit = {
                viewModel.exitQuiz()
                onBack()
            },
            modifier = modifier
        )
        return
    }

    val currentQ = state.questions.getOrNull(state.currentIndex) ?: state.questions.first()
    val total = state.questions.size

    Scaffold(
        modifier = modifier.testTag("active_quiz_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "AI Mock Test",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = state.documentTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.exitQuiz()
                        onBack()
                    }, modifier = Modifier.testTag("exit_quiz_btn")) {
                        Icon(Icons.Default.Close, contentDescription = "Exit")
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Progress
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${state.currentIndex + 1} of $total",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    DifficultyChip(difficulty = currentQ.difficulty)
                }

                LinearProgressIndicator(
                    progress = { (state.currentIndex + 1).toFloat() / total },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Question Card & Options
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            text = currentQ.question,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            lineHeight = 24.sp
                        )
                    }

                    // Options list
                    val options = if (currentQ.options.isNotEmpty()) {
                        currentQ.options
                    } else {
                        listOf("True", "False", "Partially True", "Cannot be determined")
                    }

                    items(options.size) { idx ->
                        val optionText = options[idx]
                        val isSelected = state.selectedOptionIndex == idx
                        val isCorrectOption = idx == currentQ.correctOptionIndex

                        val (cardBg, borderColor, textColor) = when {
                            state.isAnswerChecked && isCorrectOption -> Triple(EmeraldContainer, EmeraldSuccess, EmeraldSuccess)
                            state.isAnswerChecked && isSelected && !isCorrectOption -> Triple(RoseContainer, RoseError, RoseError)
                            isSelected -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary)
                            else -> Triple(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), MaterialTheme.colorScheme.onSurface)
                        }

                        Card(
                            onClick = { viewModel.selectQuizOption(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quiz_option_$idx"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) textColor else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = ('A' + idx).toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
                                    modifier = Modifier.weight(1f)
                                )

                                if (state.isAnswerChecked) {
                                    if (isCorrectOption) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = EmeraldSuccess)
                                    } else if (isSelected) {
                                        Icon(Icons.Default.Cancel, contentDescription = "Incorrect", tint = RoseError)
                                    }
                                }
                            }
                        }
                    }

                    // Explanation Box
                    if (state.isAnswerChecked) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (state.selectedOptionIndex == currentQ.correctOptionIndex) "✅ Correct!" else "❌ Incorrect",
                                        fontWeight = FontWeight.Bold,
                                        color = if (state.selectedOptionIndex == currentQ.correctOptionIndex) EmeraldSuccess else RoseError
                                    )
                                    Text(
                                        text = currentQ.explanation.ifBlank { currentQ.answer },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Buttons
            if (!state.isAnswerChecked) {
                Button(
                    onClick = { viewModel.checkQuizAnswer() },
                    enabled = state.selectedOptionIndex != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("check_answer_btn"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Check Answer", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            } else {
                Button(
                    onClick = { viewModel.nextQuizQuestion() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("next_question_btn"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (state.currentIndex < total - 1) "Next Question →" else "Complete Quiz 🎯",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
fun QuizScorecardView(
    result: com.example.data.model.QuizResultEntity,
    onRetake: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.testTag("quiz_scorecard_view")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(
                            if (result.scorePercentage >= 80) EmeraldContainer else if (result.scorePercentage >= 50) AmberContainer else RoseContainer,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (result.scorePercentage >= 80) "🏆" else if (result.scorePercentage >= 50) "🎯" else "💡",
                        fontSize = 44.sp
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (result.scorePercentage >= 80) "Outstanding Result!" else if (result.scorePercentage >= 50) "Good Effort!" else "Keep Practicing!",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = result.documentTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Score Stat Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${result.scorePercentage}%", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                            Text(text = "Accuracy", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        VerticalDivider(modifier = Modifier.height(40.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${result.correctCount} / ${result.totalQuestions}", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                            Text(text = "Score", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Weak Topics Detected
            if (result.weakTopics.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = RoseContainer.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.AutoMirrored.Filled.TrendingDown, contentDescription = null, tint = RoseError)
                                Text(
                                    text = "Weak Topics Detected",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoseError
                                )
                            }
                            result.weakTopics.forEach { topic ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("•", color = RoseError)
                                    Text(text = topic, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Recommendation: ${result.recommendedRevision}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetake,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("retake_quiz_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Retake")
                    }

                    Button(
                        onClick = onExit,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("done_quiz_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Finish")
                    }
                }
            }
        }
    }
}
