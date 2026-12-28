package com.example.attendance.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import java.util.Calendar

class ScheduleDao(private val helper: AppDbHelper) {

    fun insert(
        userId: Long, name: String, teacher: String, location: String,
        weekday: Int, start: Int, end: Int
    ): Boolean {
        val values = ContentValues().apply {
            put("user_id", userId)
            put("course_name", name)
            put("teacher", teacher)
            put("location", location)
            put("weekday", weekday)
            put("start_section", start)
            put("end_section", end)
        }
        return helper.writableDatabase.insert("schedule", null, values) != -1L
    }

    fun update(
        id: Long, name: String, teacher: String, location: String,
        weekday: Int, start: Int, end: Int
    ): Boolean {
        val values = ContentValues().apply {
            put("course_name", name)
            put("teacher", teacher)
            put("location", location)
            put("weekday", weekday)
            put("start_section", start)
            put("end_section", end)
        }
        return helper.writableDatabase.update(
            "schedule", values, "id=?", arrayOf(id.toString())
        ) > 0
    }

    fun delete(id: Long): Boolean =
        helper.writableDatabase.delete("schedule", "id=?", arrayOf(id.toString())) > 0

    fun findById(id: Long): Schedule? {
        helper.readableDatabase.rawQuery(
            "SELECT id,user_id,course_name,teacher,location,weekday,start_section,end_section " +
                "FROM schedule WHERE id=?", arrayOf(id.toString())
        ).use { c ->
            if (c.moveToFirst()) return readSchedule(c, "")
        }
        return null
    }

    fun queryByWeekday(userId: Long, weekday: Int, date: String): List<Schedule> {
        val list = mutableListOf<Schedule>()
        helper.readableDatabase.rawQuery(
            """SELECT s.id, s.user_id, s.course_name, s.teacher, s.location,
                      s.weekday, s.start_section, s.end_section, IFNULL(c.status,'')
               FROM schedule s
               LEFT JOIN checkin c ON c.schedule_id = s.id
                    AND c.user_id = s.user_id AND c.check_date = ?
               WHERE s.user_id = ? AND s.weekday = ?
               ORDER BY s.start_section""",
            arrayOf(date, userId.toString(), weekday.toString())
        ).use { c ->
            while (c.moveToNext()) {
                val item = readSchedule(c, c.getString(8))
                list.add(item.copy(startTime = sectionStartTime(item.startSection)))
            }
        }
        return list
    }

    fun queryUpcoming(now: Calendar, advanceMin: Int): List<Schedule> {
        val weekday = calendarWeekday(now)
        val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.CHINA)
            .format(now.time)
        val today = queryByWeekday(-1L, weekday, date) // placeholder, replaced below
        return today
    }

    fun queryUpcomingForUser(userId: Long, now: Calendar, advanceMin: Int): List<Schedule> {
        val weekday = calendarWeekday(now)
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.CHINA)
        val date = fmt.format(now.time)
        val result = mutableListOf<Schedule>()
        for (s in queryByWeekday(userId, weekday, date)) {
            val start = sectionStartMillis(now, s.startSection)
            val diff = start - now.timeInMillis
            if (diff in 0..(advanceMin * 60_000L)) result.add(s)
        }
        return result
    }

    private fun readSchedule(c: android.database.Cursor, status: String): Schedule {
        val start = c.getInt(6)
        return Schedule(
            id = c.getLong(0), userId = c.getLong(1), courseName = c.getString(2),
            teacher = c.getString(3) ?: "", location = c.getString(4) ?: "",
            weekday = c.getInt(5), startSection = start, endSection = c.getInt(7),
            status = status, startTime = sectionStartTime(start)
        )
    }

    companion object {
        private val SECTION_TIMES = arrayOf(
            "08:00", "08:55", "10:00", "10:55", "14:30",
            "15:25", "16:20", "17:15", "19:00", "19:55", "20:50", "21:45"
        )
        fun sectionStartTime(section: Int): String =
            SECTION_TIMES.getOrElse(section - 1) { "08:00" }

        fun calendarWeekday(cal: Calendar): Int {
            return when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1; Calendar.TUESDAY -> 2; Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4; Calendar.FRIDAY -> 5; Calendar.SATURDAY -> 6
                else -> 7
            }
        }

        fun sectionStartMillis(now: Calendar, section: Int): Long {
            val hm = sectionStartTime(section).split(":")
            val c = now.clone() as Calendar
            c.set(Calendar.HOUR_OF_DAY, hm[0].toInt())
            c.set(Calendar.MINUTE, hm[1].toInt())
            c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
            return c.timeInMillis
        }
    }
}
