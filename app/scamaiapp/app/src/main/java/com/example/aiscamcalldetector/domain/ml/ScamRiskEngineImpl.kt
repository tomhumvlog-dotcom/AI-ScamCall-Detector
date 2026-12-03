package com.example.aiscamcalldetector.domain.ml

import java.util.Locale
import kotlin.math.min

class ScamRiskEngineImpl : ScamRiskEngine {

    // Weight configuration for Risk Fusion (w1 + w2 + w3 = 1.0)
    private val w1Metadata = 0.30f
    private val w2Content = 0.45f
    private val w3Behavior = 0.25f

    override suspend fun analyzeCallRisk(
        phoneNumber: String?,
        isBlacklisted: Boolean,
        conversationText: String?
    ): ScamAnalysisResult {
        // 1. Metadata Risk (R_metadata)
        val metadataRisk = if (isBlacklisted) {
            1.0f
        } else if (phoneNumber != null && (phoneNumber.startsWith("+88") || phoneNumber.startsWith("00"))) {
            0.60f // Foreign / unknown suspicious prefix
        } else {
            0.0f
        }

        // Handle missing audio / conversation text case
        if (conversationText.isNullOrBlank()) {
            val totalScore = metadataRisk * w1Metadata
            val label = when {
                isBlacklisted || totalScore >= 0.30f -> RiskLabel.SCAM
                metadataRisk > 0.0f -> RiskLabel.SUSPICIOUS
                else -> RiskLabel.SUSPICIOUS // Never guarantee 100% safety when audio is missing
            }
            return ScamAnalysisResult(
                riskScore = min(1.0f, totalScore),
                riskLabel = label,
                detectedBehaviors = emptyList(),
                evidence = emptyList(),
                metadataScore = metadataRisk,
                contentScore = 0.0f,
                behaviorScore = 0.0f,
                note = "Chưa phân tích nội dung hội thoại (chỉ đánh giá qua metadata)"
            )
        }

        // 2. Content & Behavior Risk Analysis
        val normalizedText = conversationText.uppercase(Locale.ROOT)
        val detectedBehaviors = mutableListOf<ScamBehavior>()
        val evidenceList = mutableListOf<String>()

        var totalBehaviorWeight = 0.0f
        var matchCount = 0

        for (behavior in ScamBehavior.entries) {
            var behaviorMatched = false
            for (kw in behavior.keywords) {
                if (normalizedText.contains(kw)) {
                    evidenceList.add(kw)
                    matchCount++
                    behaviorMatched = true
                }
            }
            if (behaviorMatched) {
                detectedBehaviors.add(behavior)
                totalBehaviorWeight += behavior.weight
            }
        }

        // Compute R_behavior based on total matched weight (capped at 1.0)
        val behaviorRisk = min(1.0f, totalBehaviorWeight)

        // Compute R_content based on match density and phrase complexity
        val contentRisk = min(1.0f, (matchCount * 0.20f) + (detectedBehaviors.size * 0.15f))

        // 3. Risk Fusion: R = w1 * R_metadata + w2 * R_content + w3 * R_behavior
        var fusedScore = (w1Metadata * metadataRisk) + (w2Content * contentRisk) + (w3Behavior * behaviorRisk)

        // If explicitly blacklisted, boost minimum risk
        if (isBlacklisted) {
            fusedScore = fusedScore.coerceAtLeast(0.85f)
        }

        val finalScore = min(1.0f, fusedScore)

        val riskLabel = when {
            finalScore >= 0.60f -> RiskLabel.SCAM
            finalScore >= 0.30f -> RiskLabel.SUSPICIOUS
            else -> RiskLabel.NON_SCAM
        }

        return ScamAnalysisResult(
            riskScore = finalScore,
            riskLabel = riskLabel,
            detectedBehaviors = detectedBehaviors.distinct(),
            evidence = evidenceList.distinct(),
            metadataScore = metadataRisk,
            contentScore = contentRisk,
            behaviorScore = behaviorRisk,
            note = null
        )
    }
}
