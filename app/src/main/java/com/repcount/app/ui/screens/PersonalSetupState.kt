package com.repcount.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.HeightUnit
import com.repcount.app.domain.profile.HeightValue
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.PersonalProfileRules
import com.repcount.app.domain.profile.WeightUnit
import com.repcount.app.domain.profile.WeightValue

internal enum class PersonalSetupStep(val number: Int) {
    Gender(1),
    Age(2),
    Height(3),
    Weight(4),
    Confirmation(5),
}

@Stable
internal class PersonalSetupState(
    step: PersonalSetupStep,
    gender: GenderSelection?,
    ageValue: Int,
    selectedAge: Int?,
    heightCentimetersValue: Int,
    selectedHeightCentimeters: Int?,
    heightUnit: HeightUnit,
    weightGramsValue: Int,
    selectedWeightGrams: Int?,
    weightUnit: WeightUnit,
) {
    var step by mutableStateOf(step)
    var gender by mutableStateOf(gender)
    var ageValue by mutableIntStateOf(ageValue)
    var selectedAge by mutableStateOf(selectedAge)
    var heightCentimetersValue by mutableIntStateOf(heightCentimetersValue)
    var selectedHeightCentimeters by mutableStateOf(selectedHeightCentimeters)
    var heightUnit by mutableStateOf(heightUnit)
    var weightGramsValue by mutableIntStateOf(weightGramsValue)
    var selectedWeightGrams by mutableStateOf(selectedWeightGrams)
    var weightUnit by mutableStateOf(weightUnit)

    val currentProfile: PersonalProfile
        get() = PersonalProfile(
            gender = gender,
            age = selectedAge,
            height = selectedHeightCentimeters?.let(::HeightValue),
            weight = selectedWeightGrams?.let(::WeightValue),
        )

    val normalizedHeight: HeightValue
        get() = PersonalProfileRules.normalizeHeightCentimeters(heightCentimetersValue)

    val normalizedWeight: WeightValue
        get() = WeightValue(weightGramsValue.coerceIn(PersonalProfileRules.weightGramsRange))

    fun moveBack(): Boolean {
        if (step == PersonalSetupStep.Gender) {
            return false
        }
        step = PersonalSetupStep.entries[step.ordinal - 1]
        return true
    }

    fun moveNext() {
        if (step != PersonalSetupStep.Confirmation) {
            step = PersonalSetupStep.entries[step.ordinal + 1]
        }
    }

    fun updateAge(value: Int) {
        ageValue = PersonalProfileRules.normalizeAge(value)
    }

    fun confirmAge() {
        selectedAge = PersonalProfileRules.normalizeAge(ageValue)
        moveNext()
    }

    fun skipAge() {
        selectedAge = null
        moveNext()
    }

    fun updateHeight(value: HeightValue) {
        heightCentimetersValue = value.centimeters
    }

    fun confirmHeight() {
        selectedHeightCentimeters = PersonalProfileRules.normalizeHeightCentimeters(heightCentimetersValue).centimeters
        moveNext()
    }

    fun skipHeight() {
        selectedHeightCentimeters = null
        moveNext()
    }

    fun updateWeight(value: WeightValue) {
        weightGramsValue = value.grams
    }

    fun confirmWeight() {
        selectedWeightGrams = weightGramsValue.coerceIn(PersonalProfileRules.weightGramsRange)
        moveNext()
    }

    fun skipWeight() {
        selectedWeightGrams = null
        moveNext()
    }

    fun editFromStart() {
        step = PersonalSetupStep.Gender
    }

    companion object {
        fun fromProfile(profile: PersonalProfile): PersonalSetupState {
            return PersonalSetupState(
                step = PersonalSetupStep.Gender,
                gender = profile.gender,
                ageValue = profile.age ?: PersonalProfileRules.defaultAge,
                selectedAge = profile.age,
                heightCentimetersValue = profile.height?.centimeters ?: PersonalProfileRules.defaultHeightCentimeters,
                selectedHeightCentimeters = profile.height?.centimeters,
                heightUnit = if (profile.height != null) HeightUnit.Metric else HeightUnit.Imperial,
                weightGramsValue = profile.weight?.grams ?: PersonalProfileRules.defaultWeightGrams,
                selectedWeightGrams = profile.weight?.grams,
                weightUnit = if (profile.weight != null) WeightUnit.Kilograms else WeightUnit.Pounds,
            )
        }

        val Saver: Saver<PersonalSetupState, Any> = listSaver(
            save = { state ->
                listOf(
                    state.step.name,
                    state.gender?.name,
                    state.ageValue,
                    state.selectedAge,
                    state.heightCentimetersValue,
                    state.selectedHeightCentimeters,
                    state.heightUnit.name,
                    state.weightGramsValue,
                    state.selectedWeightGrams,
                    state.weightUnit.name,
                )
            },
            restore = { values ->
                PersonalSetupState(
                    step = enumValueOrDefault(values.stringAt(0), PersonalSetupStep.Gender),
                    gender = enumValueOrNull(values.stringAtOrNull(1)),
                    ageValue = values.intAt(2, PersonalProfileRules.defaultAge),
                    selectedAge = values.intOrNullAt(3),
                    heightCentimetersValue = values.intAt(4, PersonalProfileRules.defaultHeightCentimeters),
                    selectedHeightCentimeters = values.intOrNullAt(5),
                    heightUnit = enumValueOrDefault(values.stringAt(6), HeightUnit.Imperial),
                    weightGramsValue = values.intAt(7, PersonalProfileRules.defaultWeightGrams),
                    selectedWeightGrams = values.intOrNullAt(8),
                    weightUnit = enumValueOrDefault(values.stringAt(9), WeightUnit.Pounds),
                )
            },
        )
    }
}

@Composable
internal fun rememberPersonalSetupState(initialProfile: PersonalProfile): PersonalSetupState {
    return rememberSaveable(saver = PersonalSetupState.Saver) {
        PersonalSetupState.fromProfile(initialProfile)
    }
}

private fun List<Any?>.stringAt(index: Int): String {
    return (getOrNull(index) as? String).orEmpty()
}

private fun List<Any?>.stringAtOrNull(index: Int): String? {
    return getOrNull(index) as? String
}

private fun List<Any?>.intAt(index: Int, fallback: Int): Int {
    return getOrNull(index) as? Int ?: fallback
}

private fun List<Any?>.intOrNullAt(index: Int): Int? {
    return getOrNull(index) as? Int
}

private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String, fallback: T): T {
    return enumValueOrNull(value) ?: fallback
}

private inline fun <reified T : Enum<T>> enumValueOrNull(value: String?): T? {
    if (value == null) return null
    return runCatching { enumValueOf<T>(value) }.getOrNull()
}
