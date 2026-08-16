package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DefaultSampleData
import com.example.data.local.StudyDatabase
import com.example.data.model.*
import com.example.data.parser.StudyContentProcessor
import com.example.data.repository.SearchResults
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface ProcessingState {
    data object Idle : ProcessingState
    data class Processing(val step: String, val progress: Float) : ProcessingState
    data class Success(val documentId: String, val title: String) : ProcessingState
    data class Error(val message: String) : ProcessingState
}

data class ActiveQuizState(
    val documentId: String = "",
    val documentTitle: String = "",
    val subject: String = "",
    val questions: List<PracticeQuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val isAnswerChecked: Boolean = false,
    val correctCount: Int = 0,
    val userAnswers: MutableMap<Int, Int> = mutableMapOf(), // questionIndex -> selectedOptionIndex
    val isCompleted: Boolean = false,
    val quizResult: QuizResultEntity? = null
)

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = StudyDatabase.getDatabase(application, viewModelScope)
    private val repository = StudyRepository(database.studyDao())

    val documents = repository.allDocuments.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val studentProfile = repository.studentProfile.map {
        it ?: DefaultSampleData.initialProfile
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DefaultSampleData.initialProfile
    )

    val weakTopics = repository.weakTopics.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allPYQs = repository.allPYQs.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val allQuizResults = repository.allQuizResults.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val bookmarkedDocs = repository.bookmarkedDocuments.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val bookmarkedFlashcards = repository.bookmarkedFlashcards.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val bookmarkedQuestions = repository.bookmarkedQuestions.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    // Current selected document for study dashboard
    private val _selectedDocId = MutableStateFlow<String?>(null)
    val selectedDocId = _selectedDocId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedDocument = _selectedDocId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else documents.map { list -> list.find { it.id == id } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentSummary = _selectedDocId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else repository.getSummaryForDocument(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentFlashcards = _selectedDocId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else repository.getFlashcardsForDocument(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentQuestions = _selectedDocId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else repository.getQuestionsForDocument(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Processing State
    private val _processingState = MutableStateFlow<ProcessingState>(ProcessingState.Idle)
    val processingState = _processingState.asStateFlow()

    // Active Quiz State
    private val _activeQuiz = MutableStateFlow<ActiveQuizState?>(null)
    val activeQuiz = _activeQuiz.asStateFlow()

    // Global Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<SearchResults?>(null)
    val searchResults = _searchResults.asStateFlow()

    fun selectDocument(docId: String) {
        _selectedDocId.value = docId
    }

    fun resetProcessingState() {
        _processingState.value = ProcessingState.Idle
    }

    // Process PDF Document
    fun processPdf(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _processingState.value = ProcessingState.Processing("Extracting text from PDF...", 0.2f)
                val extractResult = StudyContentProcessor.extractTextFromUri(getApplication(), uri)
                if (extractResult.isFailure) {
                    _processingState.value = ProcessingState.Error(extractResult.exceptionOrNull()?.message ?: "Failed to read PDF")
                    return@launch
                }

                val (fileName, text) = extractResult.getOrThrow()
                _processingState.value = ProcessingState.Processing("Detecting chapters and key concepts...", 0.5f)

                val profile = studentProfile.value
                val cleanTitle = fileName.removeSuffix(".pdf").replace("_", " ").replace("-", " ")

                _processingState.value = ProcessingState.Processing("Generating AI summaries, flashcards, PYQs & quizzes...", 0.8f)
                val doc = repository.processAndSaveStudyMaterial(
                    title = cleanTitle,
                    rawContent = text,
                    sourceType = SourceType.PDF,
                    classLevel = profile.classLevel,
                    board = profile.board
                )

                _selectedDocId.value = doc.id
                _processingState.value = ProcessingState.Success(doc.id, doc.title)
            } catch (e: Exception) {
                _processingState.value = ProcessingState.Error(e.localizedMessage ?: "Unexpected processing error")
            }
        }
    }

    // Process YouTube URL
    fun processYouTube(url: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _processingState.value = ProcessingState.Processing("Validating YouTube video URL...", 0.15f)
                val videoId = StudyContentProcessor.extractYouTubeVideoId(url)
                if (videoId == null) {
                    _processingState.value = ProcessingState.Error("Invalid YouTube URL. Please provide a valid video or shorts link (e.g., https://www.youtube.com/watch?v=...)")
                    return@launch
                }

                _processingState.value = ProcessingState.Processing("Retrieving video captions/transcript...", 0.45f)
                val transcriptResult = StudyContentProcessor.fetchYouTubeTranscript(videoId)
                if (transcriptResult.isFailure) {
                    _processingState.value = ProcessingState.Error(transcriptResult.exceptionOrNull()?.message ?: "Transcript unavailable for this video.")
                    return@launch
                }

                val content = transcriptResult.getOrThrow()
                val profile = studentProfile.value
                val videoTitle = content.lines().firstOrNull()?.removePrefix("Video Title:")?.trim() ?: "YouTube Educational Video"

                _processingState.value = ProcessingState.Processing("Generating structured chapter notes & study cards...", 0.8f)
                val doc = repository.processAndSaveStudyMaterial(
                    title = videoTitle,
                    rawContent = content,
                    sourceType = SourceType.YOUTUBE,
                    classLevel = profile.classLevel,
                    board = profile.board
                )

                _selectedDocId.value = doc.id
                _processingState.value = ProcessingState.Success(doc.id, doc.title)
            } catch (e: Exception) {
                _processingState.value = ProcessingState.Error(e.localizedMessage ?: "Failed to process YouTube video")
            }
        }
    }

    // Process Text / Chapter Note
    fun processDirectText(title: String, content: String, subject: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _processingState.value = ProcessingState.Processing("Analyzing educational content...", 0.4f)
                val profile = studentProfile.value
                val doc = repository.processAndSaveStudyMaterial(
                    title = title,
                    rawContent = content,
                    sourceType = SourceType.TEXT_NOTE,
                    classLevel = profile.classLevel,
                    board = profile.board
                )
                _selectedDocId.value = doc.id
                _processingState.value = ProcessingState.Success(doc.id, doc.title)
            } catch (e: Exception) {
                _processingState.value = ProcessingState.Error(e.localizedMessage ?: "Failed to generate materials")
            }
        }
    }

    // Bookmarking
    fun toggleBookmarkDocument(doc: DocumentEntity) {
        viewModelScope.launch {
            repository.updateDocument(doc.copy(isBookmarked = !doc.isBookmarked))
        }
    }

    fun toggleBookmarkFlashcard(card: FlashcardEntity) {
        viewModelScope.launch {
            repository.updateFlashcard(card.copy(isBookmarked = !card.isBookmarked))
        }
    }

    fun toggleBookmarkQuestion(question: PracticeQuestionEntity) {
        viewModelScope.launch {
            repository.updateQuestion(question.copy(isBookmarked = !question.isBookmarked))
        }
    }

    // Spaced Repetition on Flashcard
    fun reviewFlashcard(card: FlashcardEntity, isEasy: Boolean) {
        viewModelScope.launch {
            val newInterval = if (isEasy) (card.intervalDays * 2).coerceAtLeast(2) else 1
            val nextReview = System.currentTimeMillis() + (newInterval * 24L * 60L * 60L * 1000L)
            repository.updateFlashcard(
                card.copy(
                    intervalDays = newInterval,
                    nextReviewAt = nextReview,
                    reviewCount = card.reviewCount + 1,
                    difficulty = if (isEasy) DifficultyLevel.EASY else DifficultyLevel.HARD
                )
            )
        }
    }

    // Delete Document
    fun deleteDocument(id: String) {
        viewModelScope.launch {
            repository.deleteDocument(id)
            if (_selectedDocId.value == id) {
                _selectedDocId.value = null
            }
        }
    }

    // Profile updates
    fun updateProfile(
        name: String,
        classLevel: String,
        board: String,
        medium: String,
        targetPercentage: Int,
        dailyGoalMinutes: Int
    ) {
        viewModelScope.launch {
            val current = studentProfile.value
            repository.updateStudentProfile(
                current.copy(
                    name = name,
                    classLevel = classLevel,
                    board = board,
                    medium = medium,
                    targetPercentage = targetPercentage,
                    dailyStudyGoalMinutes = dailyGoalMinutes
                )
            )
        }
    }

    // Search
    fun search(query: String) {
        _searchQuery.value = query
        if (query.trim().length < 2) {
            _searchResults.value = null
            return
        }
        viewModelScope.launch {
            val res = repository.performGlobalSearch(query)
            _searchResults.value = res
        }
    }

    // Interactive Quiz Session
    fun startQuiz(docId: String? = null) {
        val targetDoc = if (docId != null) {
            documents.value.find { it.id == docId }
        } else {
            documents.value.firstOrNull()
        }

        if (targetDoc == null) return

        viewModelScope.launch {
            repository.getQuestionsForDocument(targetDoc.id).firstOrNull()?.let { questions ->
                // Filter questions with MCQ options
                val mcqs = questions.filter { it.type == QuestionType.MCQ && it.options.isNotEmpty() }
                val quizQuestions = if (mcqs.isNotEmpty()) mcqs else questions.take(10)

                _activeQuiz.value = ActiveQuizState(
                    documentId = targetDoc.id,
                    documentTitle = targetDoc.title,
                    subject = targetDoc.subject,
                    questions = quizQuestions,
                    currentIndex = 0,
                    selectedOptionIndex = null,
                    isAnswerChecked = false,
                    correctCount = 0,
                    userAnswers = mutableMapOf(),
                    isCompleted = false
                )
            }
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        val current = _activeQuiz.value ?: return
        if (current.isAnswerChecked) return
        _activeQuiz.value = current.copy(selectedOptionIndex = optionIndex)
    }

    fun checkQuizAnswer() {
        val current = _activeQuiz.value ?: return
        val selected = current.selectedOptionIndex ?: return
        val currentQ = current.questions.getOrNull(current.currentIndex) ?: return

        val isCorrect = selected == currentQ.correctOptionIndex
        val newCorrectCount = if (isCorrect) current.correctCount + 1 else current.correctCount
        current.userAnswers[current.currentIndex] = selected

        _activeQuiz.value = current.copy(
            isAnswerChecked = true,
            correctCount = newCorrectCount
        )
    }

    fun nextQuizQuestion() {
        val current = _activeQuiz.value ?: return
        val nextIdx = current.currentIndex + 1
        if (nextIdx < current.questions.size) {
            _activeQuiz.value = current.copy(
                currentIndex = nextIdx,
                selectedOptionIndex = null,
                isAnswerChecked = false
            )
        } else {
            finishQuiz()
        }
    }

    fun finishQuiz() {
        val current = _activeQuiz.value ?: return
        val total = current.questions.size
        val correct = current.correctCount
        val scorePercent = if (total > 0) (correct * 100) / total else 0

        val strong = mutableListOf<String>()
        val weak = mutableListOf<String>()

        current.questions.forEachIndexed { index, question ->
            val userSelected = current.userAnswers[index]
            if (userSelected == question.correctOptionIndex) {
                if (!strong.contains(question.topic)) strong.add(question.topic)
            } else {
                if (!weak.contains(question.topic)) weak.add(question.topic)
            }
        }

        val recommendation = if (weak.isNotEmpty()) {
            "Revise ${weak.first()} concepts and solve 10 practice questions."
        } else {
            "Outstanding performance! Take a mock exam to maintain top score."
        }

        val result = QuizResultEntity(
            documentId = current.documentId,
            documentTitle = current.documentTitle,
            subject = current.subject,
            totalQuestions = total,
            correctCount = correct,
            scorePercentage = scorePercent,
            strongTopics = strong,
            weakTopics = weak,
            recommendedRevision = recommendation
        )

        _activeQuiz.value = current.copy(
            isCompleted = true,
            quizResult = result
        )

        viewModelScope.launch {
            repository.saveQuizResult(result)
        }
    }

    fun exitQuiz() {
        _activeQuiz.value = null
    }
}
