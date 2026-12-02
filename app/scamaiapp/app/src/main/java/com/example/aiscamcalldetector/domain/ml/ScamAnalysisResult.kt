package com.example.aiscamcalldetector.domain.ml

enum class RiskLabel(val displayName: String) {
    NON_SCAM("An toàn"),
    SUSPICIOUS("Nghi ngờ"),
    SCAM("Cảnh báo Lừa đảo")
}

data class ScamAnalysisResult(
    val riskScore: Float, // Range 0.0f to 1.0f
    val riskLabel: RiskLabel,
    val detectedBehaviors: List<ScamBehavior>,
    val evidence: List<String>,
    val metadataScore: Float,
    val contentScore: Float,
    val behaviorScore: Float,
    val note: String? = null
)
