package com.example.attendance

import com.example.attendance.data.ScheduleValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduleValidatorTest {
    @Test fun blankName_isRejected() = assertEquals("课程名称不能为空", ScheduleValidator.validate("", 1, 2))
    @Test fun startGreaterThanEnd_isRejected() = assertEquals("结束节次不能小于开始节次", ScheduleValidator.validate("数学", 3, 2))
    @Test fun sectionOutOfRange_isRejected() = assertEquals("节次必须在 1—12 之间", ScheduleValidator.validate("数学", 0, 2))
    @Test fun validInput_returnsNull() = assertNull(ScheduleValidator.validate("高等数学", 1, 2))
}
