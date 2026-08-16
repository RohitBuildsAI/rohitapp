package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DocumentEntity
import com.example.data.model.FlashcardEntity
import com.example.data.model.PracticeQuestionEntity
import com.example.data.model.QuizResultEntity
import com.example.data.model.StudentProfileEntity
import com.example.data.model.StudySummaryEntity
import com.example.data.model.WeakTopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // --- Documents ---
    @Query("SELECT * FROM documents ORDER BY processedAtTimestamp DESC")
    fun getAllDocuments(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getDocumentById(id: String): DocumentEntity?

    @Query("SELECT * FROM documents WHERE isBookmarked = 1 ORDER BY processedAtTimestamp DESC")
    fun getBookmarkedDocuments(): Flow<List<DocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(doc: DocumentEntity)

    @Update
    suspend fun updateDocument(doc: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDocumentById(id: String)

    @Query("SELECT DISTINCT subject FROM documents ORDER BY subject ASC")
    fun getAllSubjects(): Flow<List<String>>

    // --- Study Summary ---
    @Query("SELECT * FROM study_summaries WHERE documentId = :docId")
    fun getSummaryForDocument(docId: String): Flow<StudySummaryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSummary(summary: StudySummaryEntity)

    @Query("DELETE FROM study_summaries WHERE documentId = :docId")
    suspend fun deleteSummaryForDocument(docId: String)

    // --- Flashcards ---
    @Query("SELECT * FROM flashcards WHERE documentId = :docId ORDER BY createdAt ASC")
    fun getFlashcardsForDocument(docId: String): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards ORDER BY nextReviewAt ASC")
    fun getAllFlashcards(): Flow<List<FlashcardEntity>>

    @Query("SELECT * FROM flashcards WHERE isBookmarked = 1")
    fun getBookmarkedFlashcards(): Flow<List<FlashcardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlashcards(flashcards: List<FlashcardEntity>)

    @Update
    suspend fun updateFlashcard(flashcard: FlashcardEntity)

    @Query("DELETE FROM flashcards WHERE documentId = :docId")
    suspend fun deleteFlashcardsForDocument(docId: String)

    // --- Practice Questions ---
    @Query("SELECT * FROM practice_questions WHERE documentId = :docId ORDER BY marks ASC")
    fun getQuestionsForDocument(docId: String): Flow<List<PracticeQuestionEntity>>

    @Query("SELECT * FROM practice_questions WHERE isPYQ = 1 ORDER BY marks ASC")
    fun getAllPYQQuestions(): Flow<List<PracticeQuestionEntity>>

    @Query("SELECT * FROM practice_questions WHERE documentId = :docId AND isPYQ = 1")
    fun getPYQQuestionsForDocument(docId: String): Flow<List<PracticeQuestionEntity>>

    @Query("SELECT * FROM practice_questions WHERE isBookmarked = 1")
    fun getBookmarkedQuestions(): Flow<List<PracticeQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<PracticeQuestionEntity>)

    @Update
    suspend fun updateQuestion(question: PracticeQuestionEntity)

    @Query("DELETE FROM practice_questions WHERE documentId = :docId")
    suspend fun deleteQuestionsForDocument(docId: String)

    // --- Quiz Results ---
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun getAllQuizResults(): Flow<List<QuizResultEntity>>

    @Query("SELECT * FROM quiz_results WHERE documentId = :docId ORDER BY timestamp DESC")
    fun getQuizResultsForDocument(docId: String): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResultEntity)

    // --- Student Profile ---
    @Query("SELECT * FROM student_profile WHERE id = 1")
    fun getStudentProfile(): Flow<StudentProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: StudentProfileEntity)

    // --- Weak Topics ---
    @Query("SELECT * FROM weak_topics ORDER BY accuracyPercentage ASC")
    fun getAllWeakTopics(): Flow<List<WeakTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateWeakTopic(topic: WeakTopicEntity)

    @Query("SELECT * FROM weak_topics WHERE topic = :topicName")
    suspend fun getWeakTopicByName(topicName: String): WeakTopicEntity?

    // --- Global Search ---
    @Query("""
        SELECT * FROM practice_questions 
        WHERE question LIKE '%' || :query || '%' 
        OR answer LIKE '%' || :query || '%' 
        OR topic LIKE '%' || :query || '%'
    """)
    suspend fun searchQuestions(query: String): List<PracticeQuestionEntity>

    @Query("""
        SELECT * FROM flashcards 
        WHERE question LIKE '%' || :query || '%' 
        OR answer LIKE '%' || :query || '%' 
        OR topic LIKE '%' || :query || '%'
    """)
    suspend fun searchFlashcards(query: String): List<FlashcardEntity>

    @Query("""
        SELECT * FROM documents 
        WHERE title LIKE '%' || :query || '%' 
        OR subject LIKE '%' || :query || '%' 
        OR chapter LIKE '%' || :query || '%' 
        OR rawContent LIKE '%' || :query || '%'
    """)
    suspend fun searchDocuments(query: String): List<DocumentEntity>
}
