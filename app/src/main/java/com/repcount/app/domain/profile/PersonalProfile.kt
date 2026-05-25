package com.repcount.app.domain.profile

import java.util.Locale
import kotlin.math.roundToInt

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

data class HeightValue(val centimeters: Int) {
    init {
        require(centimeters in PersonalProfileRules.heightCentimetersRange) {
            "Height must be between ${PersonalProfileRules.heightCentimetersRange.first} and ${PersonalProfileRules.heightCentimetersRange.last} cm."
        }
    }

    val totalInches: Int = (centimeters / 2.54f).roundToInt()
    val feet: Int = totalInches / 12
    val inches: Int = totalInches % 12

    fun display(unit: HeightUnit): String {
        return when (unit) {
            HeightUnit.Imperial -> "$feet'$inches\""
            HeightUnit.Metric -> "$centimeters cm"
        }
    }
}

data class WeightValue(val grams: Int) {
    init {
        require(grams in PersonalProfileRules.weightGramsRange) {
            "Weight must be between ${PersonalProfileRules.weightKilogramsRange.first} and ${PersonalProfileRules.weightKilogramsRange.last} kg."
        }
    }

    val pounds: Int = (grams / PersonalProfileRules.gramsPerPound).roundToInt()
    val kilograms: Float = grams / 1000f
    val wholeKilograms: Int = (grams / 1000f).roundToInt()

    fun display(unit: WeightUnit): String {
        return when (unit) {
            WeightUnit.Pounds -> "$pounds lb"
            WeightUnit.Kilograms -> {
                if (grams % 1000 == 0) {
                    "$wholeKilograms kg"
                } else {
                    String.format(Locale.US, "%.1f kg", kilograms)
                }
            }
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
    val heightCentimetersRange = 122..213
    val heightInchesRange = 48..84
    val weightKilogramsRange = 36..159
    val weightPoundsRange = 80..350
    val weightGramsRange = (weightKilogramsRange.first * 1000)..(weightKilogramsRange.last * 1000)

    const val defaultAge = 25
    const val defaultHeightCentimeters = 178
    const val defaultWeightGrams = 79_379
    const val gramsPerPound = 453.59237f

    fun normalizeAge(value: Int): Int = value.coerceIn(ageRange)

    fun normalizeHeightCentimeters(value: Int): HeightValue {
        return HeightValue(value.coerceIn(heightCentimetersRange))
    }

    fun normalizeHeightInches(value: Int): HeightValue {
        val centimeters = (value.coerceIn(heightInchesRange) * 2.54f).roundToInt()
        return normalizeHeightCentimeters(centimeters)
    }

    fun normalizeWeightKilograms(value: Int): WeightValue {
        return WeightValue(value.coerceIn(weightKilogramsRange) * 1000)
    }

    fun normalizeWeightPounds(value: Int): WeightValue {
        val grams = (value.coerceIn(weightPoundsRange) * gramsPerPound).roundToInt()
        return WeightValue(grams.coerceIn(weightGramsRange))
    }
}
