package com.example.skills.reminders

import android.content.Context
import com.example.memory.MemoryManager
import com.example.skills.AlexSkill

class ReminderSkill(private val memoryManager: MemoryManager) : AlexSkill {
    override val name: String = "createReminder"
    override val description: String = "Set a task reminder"

    override suspend fun execute(args: Map<String, Any>): String {
        val title = args["title"] as? String ?: "Reminder"
        val minutes = (args["minutes"] as? Number)?.toLong() ?: 10L
        val triggerTime = System.currentTimeMillis() + (minutes * 60 * 1000L)
        memoryManager.addReminder(title, triggerTime)
        return "Reminder '$title' successfully set for $minutes minutes from now."
    }
}
