package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "conversation_logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val speaker: String, // "user" or "alex"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
