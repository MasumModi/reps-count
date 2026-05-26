package com.repcount.app.domain.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BodyMassIndexCalculatorTest {
    @Test
    fun calculatesBmiFromHeightAndWeight() {
        val result = BodyMassIndexCalculator.calculate(
            height = HeightValue(centimeters = 178),
            weight = WeightValue(grams = 79_379),
        )

        requireNotNull(result)
        assertEquals(25.1f, result.value, 0.1f)
        assertEquals("25.1", result.displayValue)
        assertEquals(BodyMassIndexCategory.Overweight, result.category)
    }

    @Test
    fun categorizesAdultBmiThresholds() {
        assertEquals(BodyMassIndexCategory.Underweight, BodyMassIndexCalculator.categorize(18.4f))
        assertEquals(BodyMassIndexCategory.Healthy, BodyMassIndexCalculator.categorize(18.5f))
        assertEquals(BodyMassIndexCategory.Healthy, BodyMassIndexCalculator.categorize(24.9f))
        assertEquals(BodyMassIndexCategory.Overweight, BodyMassIndexCalculator.categorize(25f))
        assertEquals(BodyMassIndexCategory.Overweight, BodyMassIndexCalculator.categorize(29.9f))
        assertEquals(BodyMassIndexCategory.Obese, BodyMassIndexCalculator.categorize(30f))
    }

    @Test
    fun returnsNullWhenHeightOrWeightIsMissing() {
        val profileWithoutHeight = PersonalProfile(weight = WeightValue(grams = 80_000))
        val profileWithoutWeight = PersonalProfile(height = HeightValue(centimeters = 180))

        assertNull(BodyMassIndexCalculator.calculate(profileWithoutHeight))
        assertNull(BodyMassIndexCalculator.calculate(profileWithoutWeight))
    }
}
