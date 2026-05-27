package com.repcount.app.profile

import org.junit.Assert.assertEquals
import org.junit.Test

class PersonalProfileTest {
    @Test
    fun formatsImperialAndMetricHeightFromTotalInches() {
        val height = HeightValue(totalInches = 70)

        assertEquals(5, height.feet)
        assertEquals(10, height.inches)
        assertEquals(178, height.centimeters)
        assertEquals("5'10\"", height.display(HeightUnit.Imperial))
        assertEquals("178 cm", height.display(HeightUnit.Metric))
    }

    @Test
    fun clampsSetupValuesToSupportedRanges() {
        assertEquals(PersonalProfileRules.ageRange.first, PersonalProfileRules.normalizeAge(8))
        assertEquals(PersonalProfileRules.ageRange.last, PersonalProfileRules.normalizeAge(120))
        assertEquals(PersonalProfileRules.heightInchesRange.first, PersonalProfileRules.normalizeHeightInches(36).totalInches)
        assertEquals(PersonalProfileRules.weightPoundsRange.last, PersonalProfileRules.normalizeWeightPounds(600).pounds)
    }

    @Test
    fun formatsWeightInSelectedUnit() {
        val weight = WeightValue(pounds = 175)

        assertEquals("175 lb", weight.display(WeightUnit.Pounds))
        assertEquals("79.4 kg", weight.display(WeightUnit.Kilograms))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidHeightWhenBypassingRules() {
        HeightValue(totalInches = 12)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidWeightWhenBypassingRules() {
        WeightValue(pounds = 20)
    }
}
