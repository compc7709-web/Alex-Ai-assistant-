package com.example.skills.web

import android.content.Context
import com.example.native.NativeBridge
import com.example.skills.AlexSkill

class WebSkill(context: Context) : AlexSkill {
    private val nativeBridge = NativeBridge(context)
    override val name: String = "openWebsite"
    override val description: String = "Open an external website URL in the browser"

    override suspend fun execute(args: Map<String, Any>): String {
        val url = args["url"] as? String ?: "https://www.google.com"
        val success = nativeBridge.openUrl(url)
        return if (success) "Opened website: $url" else "Failed to open URL"
    }
}
