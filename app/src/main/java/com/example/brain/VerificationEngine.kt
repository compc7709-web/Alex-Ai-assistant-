package com.example.brain

data class VerificationResult(
    val isSuccessful: Boolean,
    val discrepancyReason: String?
)

class VerificationEngine {
    fun verifyAction(actionName: String, expectedOutcome: String, actualResult: String): VerificationResult {
        val success = !actualResult.contains("Error", ignoreCase = true) &&
                !actualResult.contains("Failed", ignoreCase = true) &&
                !actualResult.contains("Unknown", ignoreCase = true)

        return if (success) {
            VerificationResult(true, null)
        } else {
            VerificationResult(false, "Actual result '$actualResult' did not match expected outcome '$expectedOutcome'.")
        }
    }
}
