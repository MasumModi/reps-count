package com.repcount.app.domain.profile

import java.util.Locale

data class BodyMassIndex(
    val value: Float,
    val category: BodyMassIndexCategory,
) {
    val displayValue: String = String.format(Locale.US, "%.1f", value)
}

enum class BodyMassIndexCategory {
    Underweight,
    Healthy,
    Overweight,
    Obese,
}

object BodyMassIndexCalculator {
    const val healthyMinimum = 18.5f
    const val overweightMinimum = 25f
    const val obeseMinimum = 30f

    fun calculate(profile: PersonalProfile): BodyMassIndex? {
        return calculate(profile.height, profile.weight)
    }

    fun calculate(height: HeightValue?, weight: WeightValue?): BodyMassIndex? {
        if (height == null || weight == null) return null

        val heightMeters = height.centimeters / 100f
        val value = weight.kilograms / (heightMeters * heightMeters)
        return BodyMassIndex(
            value = value,
            category = categorize(value),
        )
    }

    fun categorize(value: Float): BodyMassIndexCategory {
        return when {
            value < healthyMinimum -> BodyMassIndexCategory.Underweight
            value < overweightMinimum -> BodyMassIndexCategory.Healthy
            value < obeseMinimum -> BodyMassIndexCategory.Overweight
            else -> BodyMassIndexCategory.Obese
        }
    }
}
