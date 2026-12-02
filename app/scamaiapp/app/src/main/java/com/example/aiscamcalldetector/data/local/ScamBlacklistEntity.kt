package com.example.aiscamcalldetector.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scam_blacklist")
data class ScamBlacklistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val phoneNumber: String,
    val reason: String,
    val addedDate: Long = System.currentTimeMillis()
)
