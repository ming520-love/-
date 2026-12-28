package com.example.attendance.work

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.attendance.R
import com.example.attendance.data.Constants
import com.example.attendance.data.Schedule
import com.example.attendance.ui.MainActivity

object NotificationHelper {
    private const val CHANNEL_ID = "class_reminder"

    fun sendClassReminder(context: Context, s: Schedule) {
        val nm = NotificationManagerCompat.from(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "上课签到提醒", NotificationManager.IMPORTANCE_HIGH
            )
            nm.createNotificationChannel(channel)
        }
        val intent = Intent(context, MainActivity::class.java).apply {
            action = Constants.ACTION_FROM_REMINDER
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("schedule_id", s.id)
        }
        val pi = PendingIntent.getActivity(
            context, s.id.toInt(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notify)
            .setContentTitle("即将上课：${s.courseName}")
            .setContentText("${s.startTime} · ${s.location}，请提前到教室并签到")
            .setContentIntent(pi).setAutoCancel(true).build()
        try {
            nm.notify(s.id.toInt(), notification)
        } catch (e: SecurityException) {
            // Android 13+ 未授予 POST_NOTIFICATIONS 时忽略通知
        }
    }
}
