package com.example.brain

class PatternLearner {
    private val commandHistory = mutableListOf<String>()

    fun recordCommand(command: String): String? {
        commandHistory.add(command.lowercase().trim())
        if (commandHistory.size > 20) {
            commandHistory.removeAt(0)
        }

        // Check for repeated patterns (e.g. open youtube twice)
        val recentCounts = commandHistory.groupingBy { it }.eachCount()
        val frequent = recentCounts.entries.find { it.value >= 3 }
        return if (frequent != null) {
            "Detected frequent workflow: '${frequent.key}' executed ${frequent.value} times."
        } else {
            null
        }
    }
}
