package com.example.multilingual

import android.content.Context
import com.example.data.AlexDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LanguageManager(private val context: Context) {
    private val dao = AlexDatabase.getDatabase(context).alexDao()

    private val _currentContext = MutableStateFlow(LanguageContext())
    val currentContext: StateFlow<LanguageContext> = _currentContext.asStateFlow()

    suspend fun detect(input: String): String {
        val detected = detectMixedLanguages(input)
        val primary = detected.firstOrNull() ?: "English"
        val secondary = if (detected.size > 1) detected.drop(1) else emptyList()
        val isCodeSwitched = detected.size > 1 || isCodeSwitched(input)

        _currentContext.value = _currentContext.value.copy(
            primaryLanguage = primary,
            secondaryLanguages = secondary,
            detectedLanguages = detected,
            confidence = 0.92f,
            responseMode = if (isCodeSwitched) ResponseMode.MIXED else _currentContext.value.responseMode
        )
        return primary
    }

    fun detectMixedLanguages(input: String): List<String> {
        val lower = input.lowercase()
        val languages = mutableListOf<String>()

        // Bengali scripts or common Romanized Bengali keywords
        if (input.matches(Regex(".*[অ-ঔক-হ्৳].*")) ||
            lower.contains("tumi") || lower.contains("amar") || lower.contains("keno") ||
            lower.contains("ajke") || lower.contains("kalke") || lower.contains("hobe") ||
            lower.contains("ekhono") || lower.contains("bolbo") || lower.contains("korbe")) {
            languages.add("Bengali")
        }

        // Hindi / Urdu / Hinglish keywords
        if (input.matches(Regex(".*[अ-हक़-ड़].*")) ||
            lower.contains("mujhe") || lower.contains("karna") || lower.contains("kaise") ||
            lower.contains("hain") || lower.contains("kaam") || lower.contains("uthna") ||
            lower.contains("baje") || lower.contains("kya")) {
            languages.add("Hindi")
        }

        // Tamil keywords
        if (input.matches(Regex(".*[அ-ஔக-ன].*")) ||
            lower.contains("naalaikku") || lower.contains("enna") || lower.contains("panra")) {
            languages.add("Tamil")
        }

        // Default or English fallback if Latin characters present
        if (languages.isEmpty() || lower.matches(Regex(".*[a-z].*"))) {
            languages.add("English")
        }

        return languages.distinct()
    }

    fun isCodeSwitched(input: String): Boolean {
        val detected = detectMixedLanguages(input)
        return detected.size > 1 || (detected.contains("Bengali") && input.contains("remind", true)) ||
                (detected.contains("Hindi") && input.contains("please", true))
    }

    suspend fun setPreference(language: String) {
        _currentContext.value = _currentContext.value.copy(userPreference = language)
        dao.setPreference(com.example.data.PreferenceEntity("language_preference", language))
    }

    suspend fun getPreference(): String? {
        val pref = dao.getPreference("language_preference")
        if (pref != null) {
            _currentContext.value = _currentContext.value.copy(userPreference = pref)
        }
        return pref
    }

    fun getResponseLanguage(context: LanguageContext): String {
        return when (context.responseMode) {
            ResponseMode.BENGALI -> "Bengali"
            ResponseMode.ENGLISH -> "English"
            ResponseMode.HINDI -> "Hindi"
            ResponseMode.URDU -> "Urdu"
            ResponseMode.TAMIL -> "Tamil"
            ResponseMode.MIXED -> "Natural Mixed (Banglish/Hinglish mirroring user style)"
            ResponseMode.AUTO -> context.primaryLanguage
        }
    }
}
