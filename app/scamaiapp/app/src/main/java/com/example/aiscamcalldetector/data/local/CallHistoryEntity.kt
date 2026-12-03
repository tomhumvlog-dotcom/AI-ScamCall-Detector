package com.example.aiscamcalldetector.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "call_history")
data class CallHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val phoneNumber: String,
    val callerName: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val riskScore: Float,
    val riskLabel: String,
    val detectedBehaviors: String, // Comma-separated or JSON list of behavior names
    val evidence: String, // Comma-separated or JSON list of evidence phrases
    val content: String? = null,
    val isTest: Boolean = false
)
