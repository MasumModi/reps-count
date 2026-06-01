package com.repcount.app.ui.screens

import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.HeightUnit
import com.repcount.app.domain.profile.HeightValue
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.PersonalProfileRules
import com.repcount.app.domain.profile.WeightUnit
import com.repcount.app.domain.profile.WeightValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalSetupStateTest {
    @Test
    fun initializesFromExistingProfileWithMetricUnits() {
        val state = PersonalSetupState.fromProfile(
            PersonalProfile(
                gender = GenderSelection.NonBinary,
                age = 32,
                height = HeightValue(centimeters = 180),
                weight = WeightValue(grams = 82_000),
            ),
        )

        assertEquals(GenderSelection.NonBinary, state.gender)
        assertEquals(32, state.ageValue)
        assertEquals(32, state.selectedAge)
        assertEquals(180, state.heightCentimetersValue)
        assertEquals(180, state.selectedHeightCentimeters)
        assertEquals(HeightUnit.Metric, state.heightUnit)
        assertEquals(82_000, state.weightGramsValue)
        assertEquals(82_000, state.selectedWeightGrams)
        assertEquals(WeightUnit.Kilograms, state.weightUnit)
    }

    @Test
    fun confirmAgeNormalizesAndAdvancesStep() {
        val state = PersonalSetupState.fromProfile(PersonalProfile())

        state.moveNext()
        state.updateAge(8)
        state.confirmAge()

        assertEquals(PersonalProfileRules.ageRange.first, state.selectedAge)
        assertEquals(PersonalSetupStep.Height, state.step)
    }

    @Test
    fun skippedHeightIsExcludedFromCurrentProfile() {
        val state = PersonalSetupState.fromProfile(
            PersonalProfile(height = HeightValue(centimeters = 180)),
        )

        state.moveNext()
        state.moveNext()
        state.skipHeight()

        assertNull(state.currentProfile.height)
        assertEquals(PersonalSetupStep.Weight, state.step)
    }

    @Test
    fun moveBackReturnsFalseOnlyAtFirstStep() {
        val state = PersonalSetupState.fromProfile(PersonalProfile())

        assertFalse(state.moveBack())

        state.moveNext()

        assertTrue(state.moveBack())
        assertEquals(PersonalSetupStep.Gender, state.step)
    }
}
