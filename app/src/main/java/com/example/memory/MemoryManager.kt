package com.example.memory

import android.content.Context
import com.example.data.AlexDatabase
import com.example.data.LogEntity
import com.example.data.PreferenceEntity
import com.example.data.ReminderEntity
import kotlinx.coroutines.flow.Flow

class MemoryManager(context: Context) {
    private val dao = AlexDatabase.getDatabase(context).alexDao()

    val reminders: Flow<List<ReminderEntity>> = dao.getAllReminders()
    val recentLogs: Flow<List<LogEntity>> = dao.getRecentLogs()

    suspend fun addReminder(title: String, time: Long) {
        dao.insertReminder(ReminderEntity(title = title, time = time))
    }

    suspend fun removeReminder(id: Long) {
        dao.deleteReminder(id)
    }

    suspend fun getPref(key: String, defaultVal: String = ""): String {
        return dao.getPreference(key) ?: defaultVal
    }

    suspend fun setPref(key: String, value: String) {
        dao.setPreference(PreferenceEntity(key = key, value = value))
    }

    suspend fun logConversation(speaker: String, message: String) {
        dao.insertLog(LogEntity(speaker = speaker, message = message))
    }
}
