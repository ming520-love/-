package com.example.attendance

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasErrorText
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.attendance.ui.ScheduleEditActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScheduleFlowTest {
    @get:Rule val rule = ActivityScenarioRule(ScheduleEditActivity::class.java)

    @Test fun emptyCourseName_showsValidationError() {
        onView(withId(R.id.btnSave)).perform(click())
        onView(withId(R.id.etName)).check(matches(hasErrorText("课程名称不能为空")))
    }
}
