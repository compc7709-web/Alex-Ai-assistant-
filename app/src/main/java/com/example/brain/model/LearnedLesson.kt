package com.example.brain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learned_lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val category: String,
    val problem: String,
    val cause: String,
    val correction: String,
    val context: String?,
    val confidence: Float,
    val successCount: Int,
    val failureCount: Int,
    val createdAt: Long,
    val updatedAt: Long
)
