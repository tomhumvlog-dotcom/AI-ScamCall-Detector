package com.example.aiscamcalldetector.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.aiscamcalldetector.MainActivity
import com.example.aiscamcalldetector.R

object NotificationHelper {

    private const val CHANNEL_ID = "scam_call_warning_channel"
    private const val CHANNEL_NAME = "Cảnh báo cuộc gọi lừa đảo"
    private const val NOTIFICATION_ID = 1001

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = "Thông báo cảnh báo khi phát hiện số điện thoại có nguy cơ lừa đảo"
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showScamWarningNotification(context: Context, phoneNumber: String, reason: String) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⚠️ CẢNH BÁO CUỘC GỌI LỪA ĐẢO!")
            .setContentText("Số điện thoại $phoneNumber nằm trong danh sách nghi vấn: $reason")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Số điện thoại $phoneNumber có nguy cơ lừa đảo cao!\nChi tiết: $reason\nHãy cẩn trọng không cung cấp OTP, mật khẩu hay chuyển tiền.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID + System.currentTimeMillis().toInt() % 1000, builder.build())
    }
}
