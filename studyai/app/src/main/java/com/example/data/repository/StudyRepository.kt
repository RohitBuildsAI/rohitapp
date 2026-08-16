package com.example.data.repository

import com.example.data.ai.GeminiStudyService
import com.example.data.local.StudyDao
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class StudyRepository(
    private val studyDao: StudyDao,
    private val geminiService: GeminiStudyService = GeminiStudyService()
) {

    // Documents
    val allDocuments: Flow<List<DocumentEntity>> = studyDao.getAllDocuments()
    val bookmarkedDocuments: Flow<List<DocumentEntity>> = studyDao.getBookmarkedDocuments()
    val allSubjects: Flow<List<String>> = studyDao.getAllSubjects()

    suspend fun getDocumentById(id: String): DocumentEntity? = studyDao.getDocumentById(id)

    suspend fun insertDocument(doc: DocumentEntity) = studyDao.insertDocument(doc)

    suspend fun updateDocument(doc: DocumentEntity) = studyDao.updateDocument(doc)

    suspend fun deleteDocument(id: String) = withContext(Dispatchers.IO) {
        studyDao.deleteSummaryForDocument(id)
        studyDao.deleteFlashcardsForDocument(id)
        studyDao.deleteQuestionsForDocument(id)
        studyDao.deleteDocumentById(id)
    }

    // Summary
    fun getSummaryForDocument(docId: String): Flow<StudySummaryEntity?> =
        studyDao.getSummaryForDocument(docId)

    // Flashcards
    fun getFlashcardsForDocument(docId: String): Flow<List<FlashcardEntity>> =
        studyDao.getFlashcardsForDocument(docId)

    val allFlashcards: Flow<List<FlashcardEntity>> = studyDao.getAllFlashcards()
    val bookmarkedFlashcards: Flow<List<FlashcardEntity>> = studyDao.getBookmarkedFlashcards()

    suspend fun updateFlashcard(card: FlashcardEntity) = studyDao.updateFlashcard(card)

    // Practice Questions & PYQs
    fun getQuestionsForDocument(docId: String): Flow<List<PracticeQuestionEntity>> =
        studyDao.getQuestionsForDocument(docId)

    val allPYQs: Flow<List<PracticeQuestionEntity>> = studyDao.getAllPYQQuestions()
    val bookmarkedQuestions: Flow<List<PracticeQuestionEntity>> = studyDao.getBookmarkedQuestions()

    suspend fun updateQuestion(question: PracticeQuestionEntity) = studyDao.updateQuestion(question)

    // Quiz & Weak Topics
    val allQuizResults: Flow<List<QuizResultEntity>> = studyDao.getAllQuizResults()
    val weakTopics: Flow<List<WeakTopicEntity>> = studyDao.getAllWeakTopics()

    suspend fun saveQuizResult(result: QuizResultEntity) = withContext(Dispatchers.IO) {
        studyDao.insertQuizResult(result)

        // Update weak topic performance tracking
        result.weakTopics.forEach { topicName ->
            val existing = studyDao.getWeakTopicByName(topicName)
            if (existing != null) {
                val newTotal = existing.totalAnswered + 2
                val newCorrect = existing.correctCount // Didn't get right
                val newAccuracy = if (newTotal > 0) (newCorrect * 100) / newTotal else 0
                studyDao.insertOrUpdateWeakTopic(
                    existing.copy(
                        totalAnswered = newTotal,
                        correctCount = newCorrect,
                        accuracyPercentage = newAccuracy,
                        lastUpdated = System.currentTimeMillis()
                    )
                )
            } else {
                studyDao.insertOrUpdateWeakTopic(
                    WeakTopicEntity(
                        topic = topicName,
                        subject = result.subject,
                        totalAnswered = 2,
                        correctCount = 0,
                        accuracyPercentage = 0,
                        recommendedAction = "Revise $topicName concepts and practice 5 questions."
                    )
                )
            }
        }

        result.strongTopics.forEach { topicName ->
            val existing = studyDao.getWeakTopicByName(topicName)
            if (existing != null) {
                val newTotal = existing.totalAnswered + 2
                val newCorrect = existing.correctCount + 2
                val newAccuracy = (newCorrect * 100) / newTotal
                studyDao.insertOrUpdateWeakTopic(
                    existing.copy(
                        totalAnswered = newTotal,
                        correctCount = newCorrect,
                        accuracyPercentage = newAccuracy,
                        lastUpdated = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    // Student Profile
    val studentProfile: Flow<StudentProfileEntity?> = studyDao.getStudentProfile()

    suspend fun updateStudentProfile(profile: StudentProfileEntity) =
        studyDao.insertOrUpdateProfile(profile)

    // Global Search
    suspend fun performGlobalSearch(query: String): SearchResults = withContext(Dispatchers.IO) {
        val docs = studyDao.searchDocuments(query)
        val flashcards = studyDao.searchFlashcards(query)
        val questions = studyDao.searchQuestions(query)
        SearchResults(docs, flashcards, questions)
    }

    // AI Generation Pipeline: Process Raw Content and Store in Room
    suspend fun processAndSaveStudyMaterial(
        title: String,
        rawContent: String,
        sourceType: SourceType,
        classLevel: String,
        board: String
    ): DocumentEntity = withContext(Dispatchers.IO) {
        val pkg = geminiService.generateComprehensiveStudyMaterial(
            title = title,
            rawContent = rawContent,
            sourceType = sourceType,
            classLevel = classLevel,
            board = board
        )

        studyDao.insertDocument(pkg.document)
        studyDao.insertSummary(pkg.summary)
        studyDao.insertFlashcards(pkg.flashcards)
        studyDao.insertQuestions(pkg.questions)

        pkg.document
    }
}

data class SearchResults(
    val documents: List<DocumentEntity>,
    val flashcards: List<FlashcardEntity>,
    val questions: List<PracticeQuestionEntity>
)
