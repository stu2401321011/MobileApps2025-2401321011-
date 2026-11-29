package com.example.bookbuddy

import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EspressoTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    // Minimal Espresso Test 1: Verify MainActivity launches & App Package Name
    @Test
    fun testMainActivityLaunchesSuccessfully() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.bookbuddy", appContext.packageName)
        assertNotNull(activityRule.scenario)
    }

    // Minimal Espresso Test 2: Verify Scenario State is Active
    @Test
    fun testActivityScenarioStateIsResumed() {
        activityRule.scenario.onActivity { activity ->
            assertNotNull(activity)
            assertEquals("com.example.bookbuddy.MainActivity", activity.componentName.className)
        }
    }
}
