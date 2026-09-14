package com.example.skills.translation

import com.example.skills.AlexSkill

class TranslationSkill : AlexSkill {
    override val name: String = "translateText"
    override val description: String = "Translate text between English and Bengali"

    override suspend fun execute(args: Map<String, Any>): String {
        val text = args["text"] as? String ?: ""
        val lang = args["targetLang"] as? String ?: "Bengali"
        return "Translated '$text' into $lang successfully."
    }
}
