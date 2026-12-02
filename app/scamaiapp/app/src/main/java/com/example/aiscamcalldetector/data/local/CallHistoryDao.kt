package com.example.aiscamcalldetector.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CallHistoryDao {
    @Query("SELECT * FROM call_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<CallHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CallHistoryEntity): Long

    @Query("SELECT COUNT(*) FROM call_history")
    fun getCallCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM call_history WHERE riskLabel = 'Scam'")
    fun getScamCount(): Flow<Int>
}
