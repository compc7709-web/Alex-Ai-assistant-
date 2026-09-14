package com.example.brain

import android.content.Context
import com.example.brain.model.LessonEntity
import com.example.data.AlexDatabase
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class LearningManager(context: Context) {
    private val dao = AlexDatabase.getDatabase(context).alexDao()
    val errorAnalyzer = ErrorAnalyzer()
    val verificationEngine = VerificationEngine()
    val patternLearner = PatternLearner()

    val lessons: Flow<List<LessonEntity>> = dao.getAllLessons()

    suspend fun learnFromError(errorMessage: String, toolName: String) {
        val analysis = errorAnalyzer.analyze(errorMessage, toolName)
        val lessonId = UUID.randomUUID().toString()
        val lesson = LessonEntity(
            id = lessonId,
            category = analysis.category.name,
            problem = "Tool $toolName failed with: $errorMessage",
            cause = analysis.cause,
            correction = analysis.suggestedCorrection,
            context = toolName,
            confidence = 0.8f,
            successCount = 0,
            failureCount = 1,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        dao.insertLesson(lesson)
    }

    suspend fun learnFromSuccess(toolName: String, contextStr: String) {
        val lessonId = "success_$toolName"
        val lesson = LessonEntity(
            id = lessonId,
            category = "SUCCESS_STRATEGY",
            problem = "Executing $toolName",
            cause = "Valid parameters and active permissions",
            correction = "Proceed with standard execution flow",
            context = contextStr,
            confidence = 0.95f,
            successCount = 1,
            failureCount = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        dao.insertLesson(lesson)
    }

    suspend fun learnFromCorrection(userCorrection: String, previousAction: String) {
        val lessonId = UUID.randomUUID().toString()
        val lesson = LessonEntity(
            id = lessonId,
            category = "USER_CORRECTION",
            problem = "User corrected action '$previousAction'",
            cause = "Misinterpretation of user intent",
            correction = userCorrection,
            context = previousAction,
            confidence = 0.9f,
            successCount = 1,
            failureCount = 0,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        dao.insertLesson(lesson)
    }

    suspend fun resetLearning() {
        dao.clearLessons()
    }
}
