package com.example.aiscamcalldetector.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlacklistDao {
    @Query("SELECT * FROM scam_blacklist ORDER BY addedDate DESC")
    fun getAllBlacklist(): Flow<List<ScamBlacklistEntity>>

    @Query("SELECT * FROM scam_blacklist WHERE phoneNumber = :phoneNumber LIMIT 1")
    suspend fun checkPhoneNumber(phoneNumber: String): ScamBlacklistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ScamBlacklistEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ScamBlacklistEntity>): List<Long>

    @Delete
    suspend fun delete(entity: ScamBlacklistEntity): Int
}
