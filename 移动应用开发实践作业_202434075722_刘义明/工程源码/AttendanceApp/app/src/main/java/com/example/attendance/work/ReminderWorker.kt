package com.example.attendance.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.attendance.data.AppDbHelper
import com.example.attendance.data.Constants
import com.example.attendance.data.ScheduleDao
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(15, TimeUnit.MINUTES)
            .setInitialDelay(1, TimeUnit.MINUTES)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "class_reminder", ExistingPeriodicWorkPolicy.UPDATE, request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork("class_reminder")
    }
}

class ReminderWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(Constants.PREFS_SETTINGS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("remind_enabled", true)) return Result.success()
        val userId = applicationContext.getSharedPreferences(Constants.PREFS_SESSION, Context.MODE_PRIVATE)
            .getLong("user_id", -1L)
        if (userId == -1L) return Result.success()
        val advanceMin = prefs.getInt("advance_min", 15)
        val dao = ScheduleDao(AppDbHelper(applicationContext))
        val now = Calendar.getInstance()
        val upcoming = dao.queryUpcomingForUser(userId, now, advanceMin)
        val state = applicationContext.getSharedPreferences("reminder_state", Context.MODE_PRIVATE)
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.CHINA).format(now.time)
        for (s in upcoming) {
            val key = "${today}_${s.id}"
            if (state.getBoolean(key, false)) continue
            NotificationHelper.sendClassReminder(applicationContext, s)
            state.edit().putBoolean(key, true).apply()
        }
        return Result.success()
    }
}
