package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class SourceType {
    PDF,
    YOUTUBE,
    TEXT_NOTE
}

enum class DifficultyLevel {
    EASY,
    MEDIUM,
    HARD
}

enum class QuestionType {
    MCQ,
    FILL_IN_BLANKS,
    TRUE_FALSE,
    SHORT_ANSWER,
    LONG_ANSWER,
    NUMERICAL
}

enum class ImportanceRank {
    VERY_IMPORTANT, // ⭐
    IMPORTANT,      // ⭐⭐
    HIGH_PRIORITY   // ⭐⭐⭐
}

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val sourceType: SourceType,
    val sourceUrlOrFileName: String,
    val rawContent: String,
    val subject: String,
    val chapter: String,
    val classLevel: String = "Class 10",
    val board: String = "CBSE",
    val processedAtTimestamp: Long = System.currentTimeMillis(),
    val isBookmarked: Boolean = false,
    val estimatedReadMinutes: Int = 5
)

@Entity(tableName = "study_summaries")
data class StudySummaryEntity(
    @PrimaryKey val documentId: String,
    val mainIdea: String,
    val importantConcepts: List<String>,
    val definitions: List<DefinitionItem>,
    val formulas: List<FormulaItem>,
    val examples: List<ExampleItem>,
    val keyPoints: List<String>,
    val quickRevisionNotes: List<String>
)

data class DefinitionItem(
    val term: String,
    val definition: String
)

data class FormulaItem(
    val title: String,
    val formula: String,
    val explanation: String
)

data class ExampleItem(
    val title: String,
    val description: String
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val documentId: String,
    val question: String,
    val answer: String,
    val topic: String,
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val createdAt: Long = System.currentTimeMillis(),
    val nextReviewAt: Long = System.currentTimeMillis(),
    val intervalDays: Int = 1,
    val easeFactor: Float = 2.5f,
    val reviewCount: Int = 0,
    val isBookmarked: Boolean = false
)

@Entity(tableName = "practice_questions")
data class PracticeQuestionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val documentId: String,
    val question: String,
    val answer: String,
    val explanation: String,
    val type: QuestionType = QuestionType.MCQ,
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val marks: Int = 2,
    val topic: String,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val isBookmarked: Boolean = false,
    val isPYQ: Boolean = false,
    val pyqYear: String? = null,
    val pyqBoard: String? = null,
    val pyqVerified: Boolean = false,
    val importanceRank: ImportanceRank = ImportanceRank.IMPORTANT,
    val whyImportant: String = "",
    val introduction: String = "",
    val mainPoints: List<String> = emptyList(),
    val conclusion: String = ""
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val documentId: String,
    val documentTitle: String,
    val subject: String,
    val timestamp: Long = System.currentTimeMillis(),
    val totalQuestions: Int,
    val correctCount: Int,
    val scorePercentage: Int,
    val strongTopics: List<String>,
    val weakTopics: List<String>,
    val recommendedRevision: String
)

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Student",
    val classLevel: String = "Class 10",
    val board: String = "Karnataka SSLC",
    val medium: String = "English",
    val targetPercentage: Int = 95,
    val dailyStudyGoalMinutes: Int = 60,
    val studyStreakDays: Int = 7,
    val lastActiveTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weak_topics")
data class WeakTopicEntity(
    @PrimaryKey val topic: String,
    val subject: String,
    val totalAnswered: Int = 0,
    val correctCount: Int = 0,
    val accuracyPercentage: Int = 0,
    val recommendedAction: String = "Revise concepts and practice 10 questions",
    val lastUpdated: Long = System.currentTimeMillis()
)
