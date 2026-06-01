package com.repcount.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.repcount.app.R
import com.repcount.app.domain.profile.BodyMassIndexCalculator
import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.HeightUnit
import com.repcount.app.domain.profile.HeightValue
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.PersonalProfileRules
import com.repcount.app.domain.profile.WeightUnit
import com.repcount.app.domain.profile.WeightValue
import com.repcount.app.ui.components.CheckIcon
import com.repcount.app.ui.components.ForwardIcon
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.InsightsIcon
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.ProfileCalibrationInsight
import com.repcount.app.ui.components.ProfileIcon
import com.repcount.app.ui.components.SettingsIcon
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens

@Composable
internal fun GenderSetupStep(
    selected: GenderSelection?,
    onSelected: (GenderSelection) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    SetupStepScaffold(
        title = stringResource(R.string.setup_gender_title),
        body = stringResource(R.string.setup_gender_body),
        actions = {
            PrimaryActionButton(
                text = stringResource(R.string.action_next),
                icon = ForwardIcon,
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext,
            )
            SkipAction(onClick = onSkip)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
            GenderOptionCard(
                label = stringResource(R.string.gender_male),
                selected = selected == GenderSelection.Male,
                icon = ProfileIcon,
                onClick = { onSelected(GenderSelection.Male) },
            )
            GenderOptionCard(
                label = stringResource(R.string.gender_female),
                selected = selected == GenderSelection.Female,
                icon = ProfileIcon,
                onClick = { onSelected(GenderSelection.Female) },
            )
            GenderOptionCard(
                label = stringResource(R.string.gender_non_binary),
                selected = selected == GenderSelection.NonBinary,
                icon = InsightsIcon,
                onClick = { onSelected(GenderSelection.NonBinary) },
            )
            GenderOptionCard(
                label = stringResource(R.string.gender_prefer_not_to_say),
                selected = selected == GenderSelection.PreferNotToSay,
                icon = SettingsIcon,
                compact = true,
                onClick = { onSelected(GenderSelection.PreferNotToSay) },
            )
        }
    }
}

@Composable
internal fun AgeSetupStep(
    age: Int,
    onAgeChange: (Int) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    SetupStepScaffold(
        title = stringResource(R.string.setup_age_title),
        body = stringResource(R.string.setup_age_body),
        actions = {
            PrimaryActionButton(
                text = stringResource(R.string.action_next),
                icon = ForwardIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext,
            )
            SkipAction(onClick = onSkip)
        },
    ) {
        NumericSelectorPanel(
            label = stringResource(R.string.setup_age_label),
            value = age.toString(),
            unit = stringResource(R.string.setup_age_unit),
            rangeLabel = stringResource(R.string.setup_range, PersonalProfileRules.ageRange.first, PersonalProfileRules.ageRange.last),
            min = PersonalProfileRules.ageRange.first,
            max = PersonalProfileRules.ageRange.last,
            current = age,
            majorInterval = 5,
            onValueChange = onAgeChange,
            onDecrease = { onAgeChange(age - 1) },
            onIncrease = { onAgeChange(age + 1) },
        )
    }
}

@Composable
internal fun HeightSetupStep(
    height: HeightValue,
    unit: HeightUnit,
    onUnitChange: (HeightUnit) -> Unit,
    onHeightChange: (HeightValue) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val currentValue = when (unit) {
        HeightUnit.Imperial -> height.totalInches
        HeightUnit.Metric -> height.centimeters
    }
    val valueRange = when (unit) {
        HeightUnit.Imperial -> PersonalProfileRules.heightInchesRange
        HeightUnit.Metric -> PersonalProfileRules.heightCentimetersRange
    }
    fun heightFromSelectedUnit(value: Int): HeightValue {
        return when (unit) {
            HeightUnit.Imperial -> PersonalProfileRules.normalizeHeightInches(value)
            HeightUnit.Metric -> PersonalProfileRules.normalizeHeightCentimeters(value)
        }
    }

    SetupStepScaffold(
        title = stringResource(R.string.setup_height_title),
        body = stringResource(R.string.setup_height_body),
        actions = {
            PrimaryActionButton(
                text = stringResource(R.string.action_next),
                icon = ForwardIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext,
            )
            SkipAction(onClick = onSkip)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp18)) {
            UnitToggle(
                values = HeightUnit.entries,
                selected = unit,
                label = { it.label },
                onSelected = onUnitChange,
            )
            NumericSelectorPanel(
                label = stringResource(R.string.setup_height_label),
                value = when (unit) {
                    HeightUnit.Imperial -> stringResource(R.string.setup_height_value_imperial, height.feet, height.inches)
                    HeightUnit.Metric -> height.centimeters.toString()
                },
                unit = if (unit == HeightUnit.Metric) stringResource(R.string.setup_height_unit_metric) else "",
                rangeLabel = if (unit == HeightUnit.Metric) {
                    stringResource(R.string.setup_height_range_metric, PersonalProfileRules.heightCentimetersRange.first, PersonalProfileRules.heightCentimetersRange.last)
                } else {
                    stringResource(R.string.setup_height_range_imperial)
                },
                min = valueRange.first,
                max = valueRange.last,
                current = currentValue,
                majorInterval = if (unit == HeightUnit.Metric) 5 else 6,
                onValueChange = { onHeightChange(heightFromSelectedUnit(it)) },
                onDecrease = { onHeightChange(heightFromSelectedUnit(currentValue - 1)) },
                onIncrease = { onHeightChange(heightFromSelectedUnit(currentValue + 1)) },
            )
        }
    }
}

@Composable
internal fun WeightSetupStep(
    weight: WeightValue,
    unit: WeightUnit,
    onUnitChange: (WeightUnit) -> Unit,
    onWeightChange: (WeightValue) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val currentValue = when (unit) {
        WeightUnit.Pounds -> weight.pounds.coerceIn(PersonalProfileRules.weightPoundsRange)
        WeightUnit.Kilograms -> weight.wholeKilograms.coerceIn(PersonalProfileRules.weightKilogramsRange)
    }
    val valueRange = when (unit) {
        WeightUnit.Pounds -> PersonalProfileRules.weightPoundsRange
        WeightUnit.Kilograms -> PersonalProfileRules.weightKilogramsRange
    }
    fun weightFromSelectedUnit(value: Int): WeightValue {
        return when (unit) {
            WeightUnit.Pounds -> PersonalProfileRules.normalizeWeightPounds(value)
            WeightUnit.Kilograms -> PersonalProfileRules.normalizeWeightKilograms(value)
        }
    }

    SetupStepScaffold(
        title = stringResource(R.string.setup_weight_title),
        body = stringResource(R.string.setup_weight_body),
        actions = {
            PrimaryActionButton(
                text = stringResource(R.string.action_next),
                icon = ForwardIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext,
            )
            SkipAction(onClick = onSkip)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp18)) {
            UnitToggle(
                values = WeightUnit.entries,
                selected = unit,
                label = { it.label },
                onSelected = onUnitChange,
            )
            NumericSelectorPanel(
                label = stringResource(R.string.setup_weight_label),
                value = currentValue.toString(),
                unit = unit.label.uppercase(),
                rangeLabel = if (unit == WeightUnit.Kilograms) {
                    stringResource(R.string.setup_weight_range_kg, PersonalProfileRules.weightKilogramsRange.first, PersonalProfileRules.weightKilogramsRange.last)
                } else {
                    stringResource(R.string.setup_weight_range_lb, PersonalProfileRules.weightPoundsRange.first, PersonalProfileRules.weightPoundsRange.last)
                },
                min = valueRange.first,
                max = valueRange.last,
                current = currentValue,
                majorInterval = if (unit == WeightUnit.Kilograms) 5 else 10,
                onValueChange = { onWeightChange(weightFromSelectedUnit(it)) },
                onDecrease = { onWeightChange(weightFromSelectedUnit(currentValue - 1)) },
                onIncrease = { onWeightChange(weightFromSelectedUnit(currentValue + 1)) },
            )
        }
    }
}

@Composable
internal fun ConfirmationSetupStep(
    profile: PersonalProfile,
    heightUnit: HeightUnit,
    weightUnit: WeightUnit,
    onEdit: () -> Unit,
    onStart: () -> Unit,
) {
    SetupStepScaffold(
        title = stringResource(R.string.setup_profile_ready_title),
        body = if (profile == PersonalProfile()) {
            stringResource(R.string.setup_profile_ready_empty)
        } else {
            stringResource(R.string.setup_profile_ready_set)
        },
        actions = {
            PrimaryActionButton(
                text = stringResource(R.string.setup_start_repcount),
                icon = CheckIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onStart,
            )
            GhostActionButton(
                text = stringResource(R.string.setup_edit_details),
                icon = ProfileIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onEdit,
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp22),
        ) {
            Box(
                modifier = Modifier
                    .size(RepDimens.Dp88)
                    .background(RepColors.Volt.copy(alpha = 0.14f), CircleShape)
                    .border(BorderStroke(RepDimens.Dp1, RepColors.Volt.copy(alpha = 0.35f)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(CheckIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp48))
            }
            HudPanel(modifier = Modifier.fillMaxWidth()) {
                SummaryGrid(profile = profile, heightUnit = heightUnit, weightUnit = weightUnit)
                Spacer(Modifier.height(RepDimens.Dp18))
                ProfileCalibrationInsight(
                    bmi = BodyMassIndexCalculator.calculate(profile),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
