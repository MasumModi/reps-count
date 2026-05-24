package com.repcount.app.profile

import kotlin.math.roundToInt
import java.util.Locale

enum class GenderSelection(val label: String) {
    Male("Male"),
    Female("Female"),
    NonBinary("Non-binary"),
    PreferNotToSay("Prefer not to say"),
}

enum class HeightUnit(val label: String) {
    Imperial("ft / in"),
    Metric("cm"),
}

enum class WeightUnit(val label: String) {
    Pounds("lb"),
    Kilograms("kg"),
}

data class HeightValue(val totalInches: Int) {
    init {
        require(totalInches in PersonalProfileRules.heightInchesRange) {
            "Height must be between ${PersonalProfileRules.heightInchesRange.first} and ${PersonalProfileRules.heightInchesRange.last} inches."
        }
    }

    val feet: Int = totalInches / 12
    val inches: Int = totalInches % 12
    val centimeters: Int = (totalInches * 2.54f).roundToInt()

    fun display(unit: HeightUnit): String {
        return when (unit) {
            HeightUnit.Imperial -> "$feet'$inches\""
            HeightUnit.Metric -> "$centimeters cm"
        }
    }
}

data class WeightValue(val pounds: Int) {
    init {
        require(pounds in PersonalProfileRules.weightPoundsRange) {
            "Weight must be between ${PersonalProfileRules.weightPoundsRange.first} and ${PersonalProfileRules.weightPoundsRange.last} lb."
        }
    }

    val kilograms: Float = pounds * 0.45359237f

    fun display(unit: WeightUnit): String {
        return when (unit) {
            WeightUnit.Pounds -> "$pounds lb"
            WeightUnit.Kilograms -> String.format(Locale.US, "%.1f kg", kilograms)
        }
    }
}

data class PersonalProfile(
    val gender: GenderSelection? = null,
    val age: Int? = null,
    val height: HeightValue? = null,
    val weight: WeightValue? = null,
)

object PersonalProfileRules {
    val ageRange = 16..99
    val heightInchesRange = 48..84
    val weightPoundsRange = 80..350

    const val defaultAge = 25
    const val defaultHeightInches = 70
    const val defaultWeightPounds = 175

    fun normalizeAge(value: Int): Int = value.coerceIn(ageRange)

    fun normalizeHeightInches(value: Int): HeightValue {
        return HeightValue(value.coerceIn(heightInchesRange))
    }

    fun normalizeWeightPounds(value: Int): WeightValue {
        return WeightValue(value.coerceIn(weightPoundsRange))
    }
}
