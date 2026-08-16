package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyViewModel

enum class StudyDashboardTab(val title: String, val icon: String) {
    SUMMARY("Summary", "📚"),
    FLASHCARDS("Flashcards", "🧠"),
    PRACTICE("Practice", "❓"),
    PYQS("PYQs", "📝"),
    IMPORTANT("Imp Questions", "⭐"),
    QA("Q&A", "✅"),
    QUICK_REVISION("Quick Revision", "⚡")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyDashboardScreen(
    viewModel: StudyViewModel,
    onBack: () -> Unit,
    onStartQuiz: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val document by viewModel.selectedDocument.collectAsState()
    val summary by viewModel.currentSummary.collectAsState()
    val flashcards by viewModel.currentFlashcards.collectAsState()
    val questions by viewModel.currentQuestions.collectAsState()
    val profile by viewModel.studentProfile.collectAsState()

    var selectedTab by remember { mutableStateOf(StudyDashboardTab.SUMMARY) }

    val doc = document
    if (doc == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        modifier = modifier.testTag("study_dashboard_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = doc.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                        Text(
                            text = "${doc.subject} • ${doc.chapter}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleBookmarkDocument(doc) },
                        modifier = Modifier.testTag("bookmark_doc_btn")
                    ) {
                        Icon(
                            imageVector = if (doc.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (doc.isBookmarked) AmberTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onStartQuiz(doc.id) },
                icon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                text = { Text("Take Quiz", fontWeight = FontWeight.Bold) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("fab_take_quiz")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Scrollable Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedTab.ordinal,
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.background,
                divider = {}
            ) {
                StudyDashboardTab.entries.forEach { tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(tab.icon, fontSize = 14.sp)
                                Text(
                                    text = tab.title,
                                    fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Tab Content
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    StudyDashboardTab.SUMMARY -> SummaryTabContent(summary = summary, docTitle = doc.title)
                    StudyDashboardTab.FLASHCARDS -> FlashcardsTabContent(
                        flashcards = flashcards,
                        onReview = { card, isEasy -> viewModel.reviewFlashcard(card, isEasy) },
                        onBookmark = { viewModel.toggleBookmarkFlashcard(it) }
                    )
                    StudyDashboardTab.PRACTICE -> PracticeQuestionsTabContent(
                        questions = questions,
                        onBookmark = { viewModel.toggleBookmarkQuestion(it) }
                    )
                    StudyDashboardTab.PYQS -> PyqTabContent(
                        questions = questions.filter { it.isPYQ },
                        defaultBoard = profile.board,
                        onBookmark = { viewModel.toggleBookmarkQuestion(it) }
                    )
                    StudyDashboardTab.IMPORTANT -> ImportantQuestionsTabContent(
                        questions = questions,
                        onBookmark = { viewModel.toggleBookmarkQuestion(it) }
                    )
                    StudyDashboardTab.QA -> QuestionsAnswersTabContent(
                        questions = questions,
                        onBookmark = { viewModel.toggleBookmarkQuestion(it) }
                    )
                    StudyDashboardTab.QUICK_REVISION -> QuickRevisionTabContent(summary = summary, docTitle = doc.title)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 1. Summary Tab Content
// -------------------------------------------------------------
@Composable
fun SummaryTabContent(
    summary: StudySummaryEntity?,
    docTitle: String,
    modifier: Modifier = Modifier
) {
    if (summary == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No summary generated for this document.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        // Main Idea Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💡 Main Idea",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        AiBadge()
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = summary.mainIdea,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // Important Concepts
        if (summary.importantConcepts.isNotEmpty()) {
            item {
                Text(
                    text = "Important Concepts",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    summary.importantConcepts.forEach { concept ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(CyanContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = CyanSecondary, modifier = Modifier.size(14.dp))
                                }
                                Text(text = concept, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Definitions
        if (summary.definitions.isNotEmpty()) {
            item {
                Text(
                    text = "📖 Key Definitions",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    summary.definitions.forEach { def ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = def.term,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(text = def.definition, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Formulas
        if (summary.formulas.isNotEmpty()) {
            item {
                Text(
                    text = "📐 Formulas & Laws",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    summary.formulas.forEach { f ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = AmberContainer.copy(alpha = 0.35f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(text = f.title, fontWeight = FontWeight.Bold, color = AmberTertiary)
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = f.formula,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (f.explanation.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(text = f.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Examples
        if (summary.examples.isNotEmpty()) {
            item {
                Text(
                    text = "🔬 Practical Examples",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    summary.examples.forEach { ex ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text = ex.title, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(2.dp))
                                Text(text = ex.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 2. Flashcards Tab Content
// -------------------------------------------------------------
@Composable
fun FlashcardsTabContent(
    flashcards: List<FlashcardEntity>,
    onReview: (FlashcardEntity, Boolean) -> Unit,
    onBookmark: (FlashcardEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    if (flashcards.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No flashcards found for this topic.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val currentCard = flashcards.getOrNull(currentIndex) ?: flashcards.first()

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(400),
        label = "card_flip"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Progress header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Card ${currentIndex + 1} of ${flashcards.size}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DifficultyChip(difficulty = currentCard.difficulty)
                IconButton(onClick = { onBookmark(currentCard) }, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (currentCard.isBookmarked) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (currentCard.isBookmarked) AmberTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / flashcards.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.primary
        )

        // 3D Flippable Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 12f * density
                }
                .clickable { isFlipped = !isFlipped }
                .testTag("flashcard_item"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (rotation > 90f) IndigoContainer else MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (rotation > 90f) IndigoPrimary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                if (rotation <= 90f) {
                    // Front of Card (Question)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "QUESTION",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = currentCard.question,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Tap to reveal answer 👆",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    // Back of Card (Answer) - Counter rotate by 180 to read correctly
                    Column(
                        modifier = Modifier.graphicsLayer { rotationY = 180f },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = EmeraldContainer
                        ) {
                            Text(
                                text = "ANSWER",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldSuccess
                            )
                        }

                        Text(
                            text = currentCard.answer,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                            textAlign = TextAlign.Center
                        )

                        if (currentCard.topic.isNotBlank()) {
                            Text(
                                text = "Topic: ${currentCard.topic}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Action Controls (Spaced Repetition & Next/Prev)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    onReview(currentCard, false)
                    if (currentIndex < flashcards.size - 1) {
                        currentIndex++
                        isFlipped = false
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("mark_difficult_btn"),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Difficult", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = {
                    onReview(currentCard, true)
                    if (currentIndex < flashcards.size - 1) {
                        currentIndex++
                        isFlipped = false
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("mark_easy_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Easy", fontWeight = FontWeight.Bold)
            }
        }

        // Prev & Next Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = {
                    if (currentIndex > 0) {
                        currentIndex--
                        isFlipped = false
                    }
                },
                enabled = currentIndex > 0
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Previous")
            }

            TextButton(
                onClick = {
                    if (currentIndex < flashcards.size - 1) {
                        currentIndex++
                        isFlipped = false
                    }
                },
                enabled = currentIndex < flashcards.size - 1
            ) {
                Text("Next")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

// -------------------------------------------------------------
// 3. Practice Questions Tab Content
// -------------------------------------------------------------
@Composable
fun PracticeQuestionsTabContent(
    questions: List<PracticeQuestionEntity>,
    onBookmark: (PracticeQuestionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    var selectedCount by remember { mutableIntStateOf(0) } // 0 = All

    val filteredQuestions = questions
        .filter { selectedDifficulty == null || it.difficulty == selectedDifficulty }
        .let { if (selectedCount > 0) it.take(selectedCount) else it }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        // Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Difficulty Filters
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = selectedDifficulty == null,
                        onClick = { selectedDifficulty = null },
                        label = { Text("All") }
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

                // Question Count Selector
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 20, 0).forEach { count ->
                        FilterChip(
                            selected = selectedCount == count,
                            onClick = { selectedCount = count },
                            label = { Text(if (count == 0) "All Qs" else "$count Qs") }
                        )
                    }
                }
            }
        }

        items(filteredQuestions) { q ->
            QuestionCardItem(question = q, onBookmark = { onBookmark(q) })
        }
    }
}

// -------------------------------------------------------------
// 4. PYQ Tab Content
// -------------------------------------------------------------
@Composable
fun PyqTabContent(
    questions: List<PracticeQuestionEntity>,
    defaultBoard: String,
    onBookmark: (PracticeQuestionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedBoard by remember { mutableStateOf(defaultBoard) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyanContainer.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.School, contentDescription = null, tint = CyanSecondary)
                        Text(
                            text = "Previous Year Questions (PYQs)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CyanSecondary
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Questions labelled 'Verified PYQ' are from past board exams. 'PYQ-Style' follow standard board patterns.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Board Selector
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Karnataka SSLC", "CBSE", "ICSE", "All Boards").forEach { b ->
                    FilterChip(
                        selected = selectedBoard == b,
                        onClick = { selectedBoard = b },
                        label = { Text(b) }
                    )
                }
            }
        }

        val filtered = questions.filter {
            selectedBoard == "All Boards" || it.pyqBoard.equals(selectedBoard, ignoreCase = true)
        }

        if (filtered.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No PYQs found for $selectedBoard.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(filtered) { q ->
                QuestionCardItem(question = q, onBookmark = { onBookmark(q) })
            }
        }
    }
}

// -------------------------------------------------------------
// 5. Important Questions Tab Content
// -------------------------------------------------------------
@Composable
fun ImportantQuestionsTabContent(
    questions: List<PracticeQuestionEntity>,
    onBookmark: (PracticeQuestionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AmberContainer.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = AmberTertiary)
                    Column {
                        Text(
                            text = "High-Priority Revision Questions",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = AmberTertiary
                        )
                        Text(
                            text = "Ranked based on syllabus weightage and recurring board patterns.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(questions) { q ->
            QuestionCardItem(question = q, onBookmark = { onBookmark(q) }, showImportance = true)
        }
    }
}

// -------------------------------------------------------------
// 6. Questions + Answers Tab Content
// -------------------------------------------------------------
@Composable
fun QuestionsAnswersTabContent(
    questions: List<PracticeQuestionEntity>,
    onBookmark: (PracticeQuestionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        items(questions) { q ->
            QuestionCardItem(question = q, onBookmark = { onBookmark(q) }, autoExpandAnswer = true)
        }
    }
}

// -------------------------------------------------------------
// 7. Quick Revision Tab Content
// -------------------------------------------------------------
@Composable
fun QuickRevisionTabContent(
    summary: StudySummaryEntity?,
    docTitle: String,
    modifier: Modifier = Modifier
) {
    if (summary == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Quick revision not generated yet.")
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 80.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = IndigoContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚡ 1-Page Rapid Revision Sheet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = IndigoPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Quick recap of formulas, laws, key points, and common exam traps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Quick Revision Bullets
        items(summary.quickRevisionNotes) { note ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(20.dp))
                    Text(text = note, style = MaterialTheme.typography.bodyMedium, lineHeight = 20.sp)
                }
            }
        }
    }
}
