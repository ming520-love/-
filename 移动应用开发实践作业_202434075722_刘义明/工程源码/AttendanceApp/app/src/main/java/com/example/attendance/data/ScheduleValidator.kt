package com.example.attendance.data

object ScheduleValidator {
    fun validate(name: String, start: Int, end: Int): String? {
        if (name.isBlank()) return "课程名称不能为空"
        if (start !in 1..12 || end !in 1..12) return "节次必须在 1—12 之间"
        if (start > end) return "结束节次不能小于开始节次"
        return null
    }
}
