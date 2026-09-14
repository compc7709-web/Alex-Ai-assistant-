package com.example.skills

interface AlexSkill {
    val name: String
    val description: String
    suspend fun execute(args: Map<String, Any>): String
}
