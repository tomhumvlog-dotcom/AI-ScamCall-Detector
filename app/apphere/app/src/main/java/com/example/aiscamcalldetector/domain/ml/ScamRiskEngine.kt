package com.example.aiscamcalldetector.domain.ml

interface ScamRiskEngine {
    /**
     * Analyzes call risk using metadata (phone number, blacklist status) and optional audio conversation text.
     * Implements Risk Fusion: R = w1 * R_metadata + w2 * R_content + w3 * R_behavior
     */
    suspend fun analyzeCallRisk(
        phoneNumber: String?,
        isBlacklisted: Boolean,
        conversationText: String?
    ): ScamAnalysisResult
}
