package com.example.multilingual

data class LanguageContext(
    val primaryLanguage: String = "English",
    val secondaryLanguages: List<String> = emptyList(),
    val detectedLanguages: List<String> = listOf("English"),
    val confidence: Float = 1.0f,
    val userPreference: String? = null,
    val responseMode: ResponseMode = ResponseMode.AUTO
)

enum class ResponseMode {
    AUTO,
    BENGALI,
    ENGLISH,
    HINDI,
    URDU,
    TAMIL,
    MIXED
}
