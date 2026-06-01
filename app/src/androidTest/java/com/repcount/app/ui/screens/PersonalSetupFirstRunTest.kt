package com.repcount.app.ui.screens

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.repcount.app.R
import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.ui.design.RepCountTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class PersonalSetupFirstRunTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun completesFirstRunProfileWithSkippedOptionalMetrics() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val preferNotToSay = context.getString(R.string.gender_prefer_not_to_say)
        val next = context.getString(R.string.action_next)
        val skip = context.getString(R.string.action_skip_for_now)
        val start = context.getString(R.string.setup_start_repcount)
        var completedProfile: PersonalProfile? = null

        composeRule.setContent {
            RepCountTheme {
                PersonalSetupScreen(
                    onBackToOnboarding = {},
                    onComplete = { completedProfile = it },
                )
            }
        }

        composeRule.onNodeWithText(preferNotToSay).performClick()
        composeRule.onNodeWithText(next).performClick()
        composeRule.onNodeWithText(skip).performClick()
        composeRule.onNodeWithText(skip).performClick()
        composeRule.onNodeWithText(skip).performClick()
        composeRule.onNodeWithText(start).performClick()

        composeRule.runOnIdle {
            val profile = completedProfile
            assertEquals(GenderSelection.PreferNotToSay, profile?.gender)
            assertNull(profile?.age)
            assertNull(profile?.height)
            assertNull(profile?.weight)
        }
    }
}
