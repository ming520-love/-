package com.example.attendance.data

data class User(val id: Long, val account: String, val name: String)

data class Schedule(
    val id: Long = 0L,
    val userId: Long = 0L,
    val courseName: String,
    val teacher: String = "",
    val location: String = "",
    val weekday: Int = 1,
    val startSection: Int = 1,
    val endSection: Int = 2,
    val status: String = "",
    val startTime: String = ""
)

data class CheckinRecord(
    val id: Long,
    val courseName: String,
    val checkDate: String,
    val checkTime: Long,
    val status: String
)

object Constants {
    const val ACTION_SCHEDULE_CHANGED = "com.example.attendance.ACTION_SCHEDULE_CHANGED"
    const val ACTION_FROM_REMINDER = "com.example.attendance.ACTION_FROM_REMINDER"
    const val REQ_SCHEDULE_EDIT = 1001
    const val PREFS_SESSION = "session"
    const val PREFS_SETTINGS = "settings"
}
