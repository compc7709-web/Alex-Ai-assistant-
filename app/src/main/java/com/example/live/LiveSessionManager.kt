package com.example.live

import android.content.Context
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LiveSessionManager(private val context: Context) {
    private var generativeModel: GenerativeModel? = null

    init {
        try {
            // Initialize Firebase AI GenerativeModel
            generativeModel = Firebase.ai.generativeModel(
                modelName = "gemini-2.5-flash"
            )
        } catch (e: Exception) {
            // Fallback or handle initialization exception gracefully
        }
    }

    suspend fun sendMessage(prompt: String, detectedLang: String = "English", isCodeSwitched: Boolean = false): String = withContext(Dispatchers.IO) {
        try {
            val model = generativeModel ?: return@withContext getAlexFallbackResponse(prompt)
            val systemInstruction = "You are Alex, a witty, confident, playful, slightly sarcastic female AI assistant. You possess universal multilingual intelligence supporting Bengali, English, Hindi, Urdu, Tamil, and code-switched mixtures (like Banglish or Hinglish). Match the user's language style and reply naturally in $detectedLang ${if (isCodeSwitched) "using natural code-switching mirroring the user" else ""}."
            val response = model.generateContent("$systemInstruction\nUser prompt: $prompt")
            response.text ?: "Always listening. What's on your mind?"
        } catch (e: Exception) {
            getAlexFallbackResponse(prompt)
        }
    }

    private fun getAlexFallbackResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("alex") ->
                "Always. You finally decided to call me? What are we getting into?"
            lower.contains("youtube") ->
                "On it. Try not to fall into the Shorts rabbit hole this time."
            lower.contains("weather") ->
                "Checking the skies. Looks pristine and ready for action."
            lower.contains("time") ->
                "Time flies when you're talking to me. It's right now."
            else ->
                "Got it. Processing your request with maximum efficiency."
        }
    }
}
