package com.example.brain

enum class ErrorCategory {
    NETWORK_ERROR,
    API_ERROR,
    PERMISSION_ERROR,
    INVALID_TOOL,
    INVALID_PARAMETER,
    TIMEOUT,
    AUDIO_FAILURE,
    USER_CORRECTION,
    UNKNOWN
}

data class ErrorAnalysisResult(
    val category: ErrorCategory,
    val cause: String,
    val suggestedCorrection: String,
    val canAutoCorrect: Boolean
)

class ErrorAnalyzer {
    fun analyze(errorMessage: String, toolName: String? = null): ErrorAnalysisResult {
        val lower = errorMessage.lowercase()
        return when {
            lower.contains("permission") || lower.contains("denied") -> ErrorAnalysisResult(
                category = ErrorCategory.PERMISSION_ERROR,
                cause = "Required system or app permission is missing.",
                suggestedCorrection = "Request permission from user before executing tool.",
                canAutoCorrect = false
            )
            lower.contains("network") || lower.contains("connect") || lower.contains("internet") -> ErrorAnalysisResult(
                category = ErrorCategory.NETWORK_ERROR,
                cause = "Network connection unavailable or timed out.",
                suggestedCorrection = "Switch to cached data or retry when connection restores.",
                canAutoCorrect = true
            )
            lower.contains("url") || lower.contains("invalid") -> ErrorAnalysisResult(
                category = ErrorCategory.INVALID_PARAMETER,
                cause = "Parameter or URL supplied to tool was malformed.",
                suggestedCorrection = "Validate and format parameters (e.g., prefix https://) before execution.",
                canAutoCorrect = true
            )
            else -> ErrorAnalysisResult(
                category = ErrorCategory.UNKNOWN,
                cause = "Unexpected execution exception: $errorMessage",
                suggestedCorrection = "Log lesson and fallback to alternative safe strategy.",
                canAutoCorrect = false
            )
        }
    }
}
