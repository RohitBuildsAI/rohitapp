package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.components.AiBadge
import com.example.ui.components.DocumentCardItem
import com.example.ui.components.QuestionCardItem
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    viewModel: StudyViewModel,
    onNavigateToDashboard: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val bookmarkedDocs by viewModel.bookmarkedDocs.collectAsState()
    val bookmarkedCards by viewModel.bookmarkedFlashcards.collectAsState()
    val bookmarkedQs by viewModel.bookmarkedQuestions.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Chapters (${bookmarkedDocs.size})", "Flashcards (${bookmarkedCards.size})", "Questions (${bookmarkedQs.size})")

    Scaffold(
        modifier = modifier.testTag("bookmarks_screen"),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Saved Bookmarks",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Slate900
                        )
                    )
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
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = Indigo600
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                color = if (selectedTab == idx) Indigo600 else Slate500
                            )
                        }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 80.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (bookmarkedDocs.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                    Text("No bookmarked chapters yet.", color = Slate500)
                                }
                            }
                        } else {
                            items(bookmarkedDocs) { doc ->
                                DocumentCardItem(
                                    doc = doc,
                                    onClick = {
                                        viewModel.selectDocument(doc.id)
                                        onNavigateToDashboard(doc.id)
                                    },
                                    onToggleBookmark = { viewModel.toggleBookmarkDocument(doc) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    1 -> {
                        if (bookmarkedCards.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                    Text("No bookmarked flashcards yet.", color = Slate500)
                                }
                            }
                        } else {
                            items(bookmarkedCards) { card ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate200.copy(alpha = 0.7f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = card.question,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Slate900)
                                        )
                                        Text(
                                            text = card.answer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Slate600
                                        )
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        if (bookmarkedQs.isEmpty()) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                                    Text("No bookmarked questions yet.", color = Slate500)
                                }
                            }
                        } else {
                            items(bookmarkedQs) { q ->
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
        }
    }
}

