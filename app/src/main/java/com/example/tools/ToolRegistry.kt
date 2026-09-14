package com.example.tools

enum class PermissionLevel {
    SAFE,
    REQUIRES_CONFIRMATION,
    RESTRICTED
}

data class ToolDefinition(
    val name: String,
    val description: String,
    val permissionLevel: PermissionLevel,
    val parameters: Map<String, String>
)

object ToolRegistry {
    val tools = listOf(
        ToolDefinition(
            name = "openWebsite",
            description = "Open an external website URL in the browser",
            permissionLevel = PermissionLevel.SAFE,
            parameters = mapOf("url" to "string")
        ),
        ToolDefinition(
            name = "searchWeb",
            description = "Search the web for real-time information",
            permissionLevel = PermissionLevel.SAFE,
            parameters = mapOf("query" to "string")
        ),
        ToolDefinition(
            name = "getCurrentTime",
            description = "Get current local date and time",
            permissionLevel = PermissionLevel.SAFE,
            parameters = emptyMap()
        ),
        ToolDefinition(
            name = "calculate",
            description = "Evaluate a mathematical expression",
            permissionLevel = PermissionLevel.SAFE,
            parameters = mapOf("expression" to "string")
        ),
        ToolDefinition(
            name = "createReminder",
            description = "Set a task reminder",
            permissionLevel = PermissionLevel.REQUIRES_CONFIRMATION,
            parameters = mapOf("title" to "string", "minutes" to "number")
        ),
        ToolDefinition(
            name = "getWeather",
            description = "Get current weather for location",
            permissionLevel = PermissionLevel.SAFE,
            parameters = mapOf("location" to "string")
        ),
        ToolDefinition(
            name = "translateText",
            description = "Translate text between English and Bengali",
            permissionLevel = PermissionLevel.SAFE,
            parameters = mapOf("text" to "string", "targetLang" to "string")
        ),
        ToolDefinition(
            name = "openApp",
            description = "Launch a native application",
            permissionLevel = PermissionLevel.REQUIRES_CONFIRMATION,
            parameters = mapOf("appName" to "string")
        )
    )
}
