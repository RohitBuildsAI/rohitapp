package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.DocumentEntity
import com.example.data.model.FlashcardEntity
import com.example.data.model.PracticeQuestionEntity
import com.example.data.model.QuizResultEntity
import com.example.data.model.StudentProfileEntity
import com.example.data.model.StudySummaryEntity
import com.example.data.model.WeakTopicEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        DocumentEntity::class,
        StudySummaryEntity::class,
        FlashcardEntity::class,
        PracticeQuestionEntity::class,
        QuizResultEntity::class,
        StudentProfileEntity::class,
        WeakTopicEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class StudyDatabase : RoomDatabase() {

    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: StudyDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): StudyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "study_ai_database"
                )
                .addCallback(StudyDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class StudyDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.studyDao())
                }
            }
        }

        private suspend fun populateInitialData(dao: StudyDao) {
            // Prepopulate initial profile
            dao.insertOrUpdateProfile(DefaultSampleData.initialProfile)

            // Prepopulate sample documents
            DefaultSampleData.sampleDocuments.forEach { doc ->
                dao.insertDocument(doc)
            }

            // Prepopulate summaries
            DefaultSampleData.sampleSummaries.forEach { summary ->
                dao.insertSummary(summary)
            }

            // Prepopulate flashcards
            dao.insertFlashcards(DefaultSampleData.sampleFlashcards)

            // Prepopulate questions
            dao.insertQuestions(DefaultSampleData.sampleQuestions)

            // Prepopulate weak topics
            DefaultSampleData.sampleWeakTopics.forEach { topic ->
                dao.insertOrUpdateWeakTopic(topic)
            }
        }
    }
}
