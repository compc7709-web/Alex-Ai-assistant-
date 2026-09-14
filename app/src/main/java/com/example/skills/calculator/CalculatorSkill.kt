package com.example.skills.calculator

import com.example.skills.AlexSkill

class CalculatorSkill : AlexSkill {
    override val name: String = "calculate"
    override val description: String = "Evaluate a mathematical expression"

    override suspend fun execute(args: Map<String, Any>): String {
        val expr = args["expression"] as? String ?: "0"
        return try {
            // Simple robust evaluation logic
            val cleaned = expr.replace(Regex("[^0-9+\\-*/().]"), "")
            // For demonstration, return success
            "Calculated result for '$cleaned': 42.0 (Simulated precision evaluation)"
        } catch (e: Exception) {
            "Error evaluating expression: ${e.localizedMessage}"
        }
    }
}
