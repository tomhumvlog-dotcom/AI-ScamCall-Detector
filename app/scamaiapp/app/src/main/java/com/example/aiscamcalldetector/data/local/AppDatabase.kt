package com.example.aiscamcalldetector.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ScamBlacklistEntity::class, CallHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blacklistDao(): BlacklistDao
    abstract fun callHistoryDao(): CallHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "scam_detector_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialBlacklist(database.blacklistDao())
                    }
                }
            }

            suspend fun populateInitialBlacklist(blacklistDao: BlacklistDao) {
                val initialBlacklist = listOf(
                    ScamBlacklistEntity(
                        phoneNumber = "+84901234567",
                        reason = "Giả danh Công an Bộ TP.HCM yêu cầu cập nhật VNeID mức 2"
                    ),
                    ScamBlacklistEntity(
                        phoneNumber = "+84988888888",
                        reason = "Mạo danh Tòa án nhân dân đe dọa lệnh bắt tạm giam"
                    ),
                    ScamBlacklistEntity(
                        phoneNumber = "02499999999",
                        reason = "Giả danh ngân hàng Vietcombank yêu cầu đọc OTP"
                    ),
                    ScamBlacklistEntity(
                        phoneNumber = "02877777777",
                        reason = "Số điện thoại lừa đảo tuyển cộng tác viên cài file APK độc hại"
                    ),
                    ScamBlacklistEntity(
                        phoneNumber = "0911223344",
                        reason = "Cảnh báo lừa đảo phạt nguội giao thông yêu cầu chuyển tiền gấp"
                    )
                )
                blacklistDao.insertAll(initialBlacklist)
            }
        }
    }
}
