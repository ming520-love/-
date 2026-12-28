package com.example.attendance

import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.attendance.ui.LoginActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginFlowTest {
    @get:Rule val rule = ActivityScenarioRule(LoginActivity::class.java)

    @Test fun wrongPassword_showsErrorToast() {
        onView(withId(R.id.etAccount)).perform(typeText("202434075722"), closeSoftKeyboard())
        onView(withId(R.id.etPassword)).perform(typeText("wrong"), closeSoftKeyboard())
        onView(withId(R.id.btnLogin)).perform(click())
        onView(withText("账号或密码错误")).check(matches(isDisplayed()))
    }
}
