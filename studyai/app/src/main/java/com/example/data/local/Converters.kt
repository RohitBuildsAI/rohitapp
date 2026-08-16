package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.DifficultyLevel
import com.example.data.model.ExampleItem
import com.example.data.model.FormulaItem
import com.example.data.model.ImportanceRank
import com.example.data.model.QuestionType
import com.example.data.model.SourceType
import com.example.data.model.DefinitionItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        if (value == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        return moshi.adapter<List<String>>(type).toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, String::class.java)
        return try {
            moshi.adapter<List<String>>(type).fromJson(value) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromDefinitionList(value: List<DefinitionItem>?): String {
        if (value == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, DefinitionItem::class.java)
        return moshi.adapter<List<DefinitionItem>>(type).toJson(value)
    }

    @TypeConverter
    fun toDefinitionList(value: String?): List<DefinitionItem> {
        if (value.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, DefinitionItem::class.java)
        return try {
            moshi.adapter<List<DefinitionItem>>(type).fromJson(value) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromFormulaList(value: List<FormulaItem>?): String {
        if (value == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, FormulaItem::class.java)
        return moshi.adapter<List<FormulaItem>>(type).toJson(value)
    }

    @TypeConverter
    fun toFormulaList(value: String?): List<FormulaItem> {
        if (value.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, FormulaItem::class.java)
        return try {
            moshi.adapter<List<FormulaItem>>(type).fromJson(value) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromExampleList(value: List<ExampleItem>?): String {
        if (value == null) return "[]"
        val type = Types.newParameterizedType(List::class.java, ExampleItem::class.java)
        return moshi.adapter<List<ExampleItem>>(type).toJson(value)
    }

    @TypeConverter
    fun toExampleList(value: String?): List<ExampleItem> {
        if (value.isNullOrEmpty()) return emptyList()
        val type = Types.newParameterizedType(List::class.java, ExampleItem::class.java)
        return try {
            moshi.adapter<List<ExampleItem>>(type).fromJson(value) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromSourceType(value: SourceType): String = value.name

    @TypeConverter
    fun toSourceType(value: String): SourceType = try {
        SourceType.valueOf(value)
    } catch (e: Exception) {
        SourceType.PDF
    }

    @TypeConverter
    fun fromDifficulty(value: DifficultyLevel): String = value.name

    @TypeConverter
    fun toDifficulty(value: String): DifficultyLevel = try {
        DifficultyLevel.valueOf(value)
    } catch (e: Exception) {
        DifficultyLevel.MEDIUM
    }

    @TypeConverter
    fun fromQuestionType(value: QuestionType): String = value.name

    @TypeConverter
    fun toQuestionType(value: String): QuestionType = try {
        QuestionType.valueOf(value)
    } catch (e: Exception) {
        QuestionType.MCQ
    }

    @TypeConverter
    fun fromImportanceRank(value: ImportanceRank): String = value.name

    @TypeConverter
    fun toImportanceRank(value: String): ImportanceRank = try {
        ImportanceRank.valueOf(value)
    } catch (e: Exception) {
        ImportanceRank.IMPORTANT
    }
}
