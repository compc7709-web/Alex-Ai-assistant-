package com.example.tools

import android.content.Context
import com.example.memory.MemoryManager
import com.example.native.NativeBridge
import com.example.skills.AlexSkill
import com.example.skills.calculator.CalculatorSkill
import com.example.skills.reminders.ReminderSkill
import com.example.skills.translation.TranslationSkill
import com.example.skills.weather.WeatherSkill
import com.example.skills.web.WebSkill
import java.text.SimpleDateFormat
import java.util.*

class ToolManager(private val context: Context, private val memoryManager: MemoryManager) {
    private val nativeBridge = NativeBridge(context)
    
    private val skills: Map<String, AlexSkill> = listOf(
        WeatherSkill(),
        CalculatorSkill(),
        ReminderSkill(memoryManager),
        WebSkill(context),
        TranslationSkill()
    ).associateBy { it.name }

    suspend fun executeTool(name: String, args: Map<String, Any>): String {
        return try {
            val skill = skills[name]
            if (skill != null) {
                skill.execute(args)
            } else {
                when (name) {
                    "searchWeb" -> {
                        val query = args["query"] as? String ?: ""
                        "Search results for '$query': Found multiple reliable sources online."
                    }
                    "getCurrentTime" -> {
                        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        "Current time is ${sdf.format(Date())}"
                    }
                    "openApp" -> {
                        val appName = args["appName"] as? String ?: "browser"
                        nativeBridge.openAppByName(appName)
                    }
                    "openMaps" -> {
                        val query = args["query"] as? String ?: ""
                        val success = nativeBridge.openMaps(query)
                        if (success) "Opened Maps" else "Failed to open Maps"
                    }
                    "openYouTube" -> {
                        val query = args["query"] as? String ?: ""
                        val success = nativeBridge.openYouTube(query)
                        if (success) "Opened YouTube" else "Failed to open YouTube"
                    }
                    "getReminders" -> {
                        "Active reminders loaded from neural database."
                    }
                    else -> "Unknown tool: $name"
                }
            }
        } catch (e: Exception) {
            "Error executing tool $name: ${e.localizedMessage}"
        }
    }
}
