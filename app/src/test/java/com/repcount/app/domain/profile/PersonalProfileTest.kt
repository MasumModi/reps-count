package com.repcount.app.domain.profile

import org.junit.Assert.assertEquals
import org.junit.Test

class PersonalProfileTest {
    @Test
    fun formatsImperialAndMetricHeightFromCentimeters() {
        val height = HeightValue(centimeters = 178)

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
        assertEquals(PersonalProfileRules.heightCentimetersRange.last, PersonalProfileRules.normalizeHeightCentimeters(500).centimeters)
        assertEquals(PersonalProfileRules.weightPoundsRange.last, PersonalProfileRules.normalizeWeightPounds(600).pounds)
        assertEquals(PersonalProfileRules.weightKilogramsRange.last, PersonalProfileRules.normalizeWeightKilograms(600).wholeKilograms)
    }

    @Test
    fun preservesEveryMetricHeightAndWeightStep() {
        assertEquals(183, PersonalProfileRules.normalizeHeightCentimeters(183).centimeters)
        assertEquals(82, PersonalProfileRules.normalizeWeightKilograms(82).wholeKilograms)
        assertEquals("183 cm", PersonalProfileRules.normalizeHeightCentimeters(183).display(HeightUnit.Metric))
        assertEquals("82 kg", PersonalProfileRules.normalizeWeightKilograms(82).display(WeightUnit.Kilograms))
    }

    @Test
    fun formatsWeightInSelectedUnit() {
        val weight = PersonalProfileRules.normalizeWeightPounds(175)

        assertEquals("175 lb", weight.display(WeightUnit.Pounds))
        assertEquals("79.4 kg", weight.display(WeightUnit.Kilograms))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidHeightWhenBypassingRules() {
        HeightValue(centimeters = 12)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidWeightWhenBypassingRules() {
        WeightValue(grams = 20_000)
    }
}
