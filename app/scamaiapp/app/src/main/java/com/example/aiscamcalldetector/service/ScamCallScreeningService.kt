package com.example.aiscamcalldetector.service

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.annotation.RequiresApi
import com.example.aiscamcalldetector.data.local.AppDatabase
import com.example.aiscamcalldetector.data.local.CallHistoryEntity
import com.example.aiscamcalldetector.domain.ml.ScamRiskEngineImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.Q)
class ScamCallScreeningService : CallScreeningService() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private val riskEngine = ScamRiskEngineImpl()

    override fun onScreenCall(callDetails: Call.Details) {
        val rawHandle = callDetails.handle?.schemeSpecificPart ?: ""
        val phoneNumber = rawHandle.ifEmpty { "Không rõ số" }

        serviceScope.launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val blacklistEntry = db.blacklistDao().checkPhoneNumber(phoneNumber)
            val isBlacklisted = blacklistEntry != null

            // Fast assessment via metadata (under 5 seconds execution)
            val analysis = riskEngine.analyzeCallRisk(
                phoneNumber = phoneNumber,
                isBlacklisted = isBlacklisted,
                conversationText = null
            )

            val reason = blacklistEntry?.reason ?: "Đánh giá theo metadata"

            if (isBlacklisted || analysis.riskScore >= 0.5f) {
                // High priority notification
                NotificationHelper.showScamWarningNotification(
                    context = applicationContext,
                    phoneNumber = phoneNumber,
                    reason = reason
                )
            }

            // Save scan event to database history
            db.callHistoryDao().insert(
                CallHistoryEntity(
                    phoneNumber = phoneNumber,
                    callerName = if (isBlacklisted) "Cảnh báo Lừa đảo" else "Cuộc gọi đến",
                    timestamp = System.currentTimeMillis(),
                    riskScore = analysis.riskScore,
                    riskLabel = analysis.riskLabel.name,
                    detectedBehaviors = analysis.detectedBehaviors.joinToString { it.labelName },
                    evidence = if (isBlacklisted) reason else analysis.note ?: "Chỉ quét metadata",
                    content = null,
                    isTest = false
                )
            )

            // Respond to Android OS call screening framework
            val response = CallResponse.Builder()
                .setDisallowCall(false)
                .setRejectCall(false)
                .setSilenceCall(false)
                .setSkipCallLog(false)
                .setSkipNotification(false)
                .build()

            respondToCall(callDetails, response)
        }
    }
}
