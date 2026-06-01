package com.repcount.app.ui.screens

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.repcount.app.R
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.ui.design.RepCountTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileEditEntryTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun opensProfileEditFromAccountSettings() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val personalSetup = context.getString(R.string.profile_personal_setup)
        var editRequested = false

        composeRule.setContent {
            RepCountTheme {
                ProfileScreen(
                    profile = PersonalProfile(),
                    sessions = emptyList(),
                    onHome = {},
                    onHistory = {},
                    onStartWorkout = {},
                    onEditProfile = { editRequested = true },
                )
            }
        }

        composeRule.onNodeWithText(personalSetup)
            .performScrollTo()
            .performClick()

        composeRule.runOnIdle {
            assertTrue(editRequested)
        }
    }
}
