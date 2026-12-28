package com.example.attendance.data

import android.content.ContentValues

class CheckinDao(private val helper: AppDbHelper) {

    fun insertOrUpdate(
        userId: Long, scheduleId: Long, date: String, time: Long, status: String
    ): Boolean {
        val db = helper.writableDatabase
        db.rawQuery(
            "SELECT id FROM checkin WHERE user_id=? AND schedule_id=? AND check_date=?",
            arrayOf(userId.toString(), scheduleId.toString(), date)
        ).use { c ->
            if (c.moveToFirst()) return false
        }
        val values = ContentValues().apply {
            put("user_id", userId); put("schedule_id", scheduleId)
            put("check_date", date); put("check_time", time); put("status", status)
        }
        return db.insert("checkin", null, values) != -1L
    }

    fun updateSignOut(userId: Long, scheduleId: Long, date: String, time: Long): Boolean {
        val values = ContentValues().apply { put("check_time", time) }
        return helper.writableDatabase.update(
            "checkin", values, "user_id=? AND schedule_id=? AND check_date=?",
            arrayOf(userId.toString(), scheduleId.toString(), date)
        ) > 0
    }

    fun monthlyStats(userId: Long, month: String): Map<String, Int> {
        val result = mutableMapOf("NORMAL" to 0, "LATE" to 0, "ABSENT" to 0)
        helper.readableDatabase.rawQuery(
            """SELECT status, COUNT(*) FROM checkin
               WHERE user_id = ? AND substr(check_date, 1, 7) = ?
               GROUP BY status""",
            arrayOf(userId.toString(), month)
        ).use { c ->
            while (c.moveToNext()) result[c.getString(0)] = c.getInt(1)
        }
        return result
    }

    fun queryByMonth(userId: Long, month: String): List<CheckinRecord> {
        val list = mutableListOf<CheckinRecord>()
        helper.readableDatabase.rawQuery(
            """SELECT c.id, s.course_name, c.check_date, c.check_time, c.status
               FROM checkin c JOIN schedule s ON c.schedule_id = s.id
               WHERE c.user_id = ? AND substr(c.check_date, 1, 7) = ?
               ORDER BY c.check_time DESC""",
            arrayOf(userId.toString(), month)
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    CheckinRecord(
                        c.getLong(0), c.getString(1), c.getString(2),
                        c.getLong(3), c.getString(4)
                    )
                )
            }
        }
        return list
    }
}
