package com.repcount.app.ui.screens

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.repcount.app.R
import com.repcount.app.ui.design.RepCountTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class OnboardingFlowTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun completesOnboardingFromFinalPage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val next = context.getString(R.string.action_next)
        val getStarted = context.getString(R.string.action_get_started)
        var completed = false

        composeRule.setContent {
            RepCountTheme {
                OnboardingScreen(onComplete = { completed = true })
            }
        }

        composeRule.onNodeWithText(next).performClick()
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.waitForIdle()
        composeRule.onNodeWithText(next).performClick()
        composeRule.mainClock.advanceTimeBy(1_000)
        composeRule.waitForIdle()
        composeRule.onNodeWithText(getStarted).performClick()

        composeRule.runOnIdle {
            assertTrue(completed)
        }
    }
}
