package com.repcount.app.ui.screens

import com.repcount.app.ui.design.RepDimens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.repcount.app.R
import com.repcount.app.domain.profile.GenderSelection
import com.repcount.app.domain.profile.HeightUnit
import com.repcount.app.domain.profile.HeightValue
import com.repcount.app.domain.profile.PersonalProfile
import com.repcount.app.domain.profile.PersonalProfileRules
import com.repcount.app.domain.profile.WeightUnit
import com.repcount.app.domain.profile.WeightValue
import com.repcount.app.ui.components.AddIcon
import com.repcount.app.ui.components.CheckIcon
import com.repcount.app.ui.components.ForwardIcon
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.IconTileButton
import com.repcount.app.ui.components.InsightsIcon
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.ProfileIcon
import com.repcount.app.ui.components.RemoveIcon
import com.repcount.app.ui.components.SettingsIcon
import com.repcount.app.ui.components.StatusPill
import com.repcount.app.ui.components.TechnicalGrid
import com.repcount.app.ui.components.TopHudBar
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import kotlin.math.abs

@Composable
fun PersonalSetupScreen(
    initialProfile: PersonalProfile = PersonalProfile(),
    onBackToOnboarding: () -> Unit,
    onComplete: (PersonalProfile) -> Unit,
) {
    var step by rememberSaveable { mutableStateOf(PersonalSetupStep.Gender) }
    var gender by rememberSaveable { mutableStateOf(initialProfile.gender) }
    var ageValue by rememberSaveable { mutableIntStateOf(initialProfile.age ?: PersonalProfileRules.defaultAge) }
    var selectedAge by rememberSaveable { mutableStateOf(initialProfile.age) }
    var heightCentimetersValue by rememberSaveable {
        mutableIntStateOf(initialProfile.height?.centimeters ?: PersonalProfileRules.defaultHeightCentimeters)
    }
    var selectedHeightCentimeters by rememberSaveable { mutableStateOf(initialProfile.height?.centimeters) }
    var heightUnit by rememberSaveable {
        mutableStateOf(if (initialProfile.height != null) HeightUnit.Metric else HeightUnit.Imperial)
    }
    var weightGramsValue by rememberSaveable {
        mutableIntStateOf(initialProfile.weight?.grams ?: PersonalProfileRules.defaultWeightGrams)
    }
    var selectedWeightGrams by rememberSaveable { mutableStateOf(initialProfile.weight?.grams) }
    var weightUnit by rememberSaveable {
        mutableStateOf(if (initialProfile.weight != null) WeightUnit.Kilograms else WeightUnit.Pounds)
    }

    fun goBack() {
        step = when (step) {
            PersonalSetupStep.Gender -> {
                onBackToOnboarding()
                PersonalSetupStep.Gender
            }
            else -> PersonalSetupStep.entries[step.ordinal - 1]
        }
    }

    fun goNext() {
        if (step != PersonalSetupStep.Confirmation) {
            step = PersonalSetupStep.entries[step.ordinal + 1]
        }
    }

    fun currentProfile(): PersonalProfile {
        return PersonalProfile(
            gender = gender,
            age = selectedAge,
            height = selectedHeightCentimeters?.let(::HeightValue),
            weight = selectedWeightGrams?.let(::WeightValue),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RepColors.Background),
    ) {
        TechnicalGrid()
        Column(Modifier.fillMaxSize()) {
            TopHudBar(
                title = stringResource(R.string.setup_step_title, step.number),
                onBack = ::goBack,
                trailingIcon = CheckIcon,
            )
            when (step) {
                PersonalSetupStep.Gender -> GenderSetupStep(
                    selected = gender,
                    onSelected = { gender = it },
                    onNext = { goNext() },
                    onSkip = {
                        gender = null
                        goNext()
                    },
                )
                PersonalSetupStep.Age -> AgeSetupStep(
                    age = ageValue,
                    onAgeChange = { ageValue = PersonalProfileRules.normalizeAge(it) },
                    onNext = {
                        selectedAge = PersonalProfileRules.normalizeAge(ageValue)
                        goNext()
                    },
                    onSkip = {
                        selectedAge = null
                        goNext()
                    },
                )
                PersonalSetupStep.Height -> HeightSetupStep(
                    height = PersonalProfileRules.normalizeHeightCentimeters(heightCentimetersValue),
                    unit = heightUnit,
                    onUnitChange = { heightUnit = it },
                    onHeightChange = { heightCentimetersValue = it.centimeters },
                    onNext = {
                        selectedHeightCentimeters = PersonalProfileRules.normalizeHeightCentimeters(heightCentimetersValue).centimeters
                        goNext()
                    },
                    onSkip = {
                        selectedHeightCentimeters = null
                        goNext()
                    },
                )
                PersonalSetupStep.Weight -> WeightSetupStep(
                    weight = WeightValue(weightGramsValue.coerceIn(PersonalProfileRules.weightGramsRange)),
                    unit = weightUnit,
                    onUnitChange = { weightUnit = it },
                    onWeightChange = { weightGramsValue = it.grams },
                    onNext = {
                        selectedWeightGrams = weightGramsValue.coerceIn(PersonalProfileRules.weightGramsRange)
                        goNext()
                    },
                    onSkip = {
                        selectedWeightGrams = null
                        goNext()
                    },
                )
                PersonalSetupStep.Confirmation -> ConfirmationSetupStep(
                    profile = currentProfile(),
                    heightUnit = heightUnit,
                    weightUnit = weightUnit,
                    onEdit = { step = PersonalSetupStep.Gender },
                    onStart = { onComplete(currentProfile()) },
                )
            }
        }
    }
}

private enum class PersonalSetupStep(val number: Int) {
    Gender(1),
    Age(2),
    Height(3),
    Weight(4),
    Confirmation(5),
}

@Composable
private fun GenderSetupStep(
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
private fun AgeSetupStep(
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
private fun HeightSetupStep(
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
private fun WeightSetupStep(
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
                value = when (unit) {
                    WeightUnit.Pounds -> currentValue.toString()
                    WeightUnit.Kilograms -> currentValue.toString()
                },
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
private fun ConfirmationSetupStep(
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.45f)), RoundedCornerShape(RepDimens.Dp8))
                        .padding(RepDimens.Dp12),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
                        Box(Modifier.size(RepDimens.Dp8).background(RepColors.Volt, CircleShape))
                        Label(stringResource(R.string.setup_system_calibrated), accent = true)
                    }
                    Icon(InsightsIcon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp18))
                }
            }
        }
    }
}

@Composable
private fun SetupStepScaffold(
    title: String,
    body: String,
    actions: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = RepSpacing.Gutter, vertical = RepDimens.Dp24),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                title,
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(RepDimens.Dp10))
            Text(
                body,
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.92f),
            )
            Spacer(Modifier.height(RepDimens.Dp28))
            content()
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = RepDimens.Dp20),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12),
            content = actions,
        )
    }
}

@Composable
private fun GenderOptionCard(
    label: String,
    selected: Boolean,
    icon: ImageVector,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) RepDimens.Dp72 else RepDimens.Dp92)
            .clip(RoundedCornerShape(RepDimens.Dp8))
            .background(if (selected) RepColors.SurfaceLow else RepColors.SurfaceLowest)
            .border(
                BorderStroke(RepDimens.Dp1, if (selected) RepColors.Volt else RepColors.Outline.copy(alpha = 0.55f)),
                RoundedCornerShape(RepDimens.Dp8),
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = RepDimens.Dp18, vertical = RepDimens.Dp14),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp16),
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) RepDimens.Dp44 else RepDimens.Dp56)
                .background(if (selected) RepColors.Volt.copy(alpha = 0.14f) else RepColors.SurfaceHigh, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) RepColors.Volt else RepColors.OnVariant)
        }
        Text(
            label,
            color = RepColors.OnSurface,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (selected) {
            Icon(CheckIcon, contentDescription = null, tint = RepColors.Volt)
        }
    }
}

@Composable
private fun NumericSelectorPanel(
    label: String,
    value: String,
    unit: String,
    rangeLabel: String,
    min: Int,
    max: Int,
    current: Int,
    majorInterval: Int,
    onValueChange: ((Int) -> Unit)? = null,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    HudPanel(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Label(label)
            StatusPill(text = rangeLabel, accent = true)
        }
        Spacer(Modifier.height(RepDimens.Dp22))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = RepDimens.Dp132),
            contentAlignment = Alignment.Center,
        ) {
            ValueRuler(
                min = min,
                max = max,
                current = current,
                majorInterval = majorInterval,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(RepDimens.Dp132),
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center) {
                Text(
                    value,
                    color = RepColors.Volt,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 58.sp, lineHeight = 60.sp),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (unit.isNotBlank()) {
                    Spacer(Modifier.width(RepDimens.Dp8))
                    Text(
                        unit,
                        color = RepColors.OnVariant,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(bottom = RepDimens.Dp10),
                    )
                }
            }
        }
        Spacer(Modifier.height(RepDimens.Dp26))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTileButton(
                icon = RemoveIcon,
                contentDescription = stringResource(R.string.cd_decrease, label),
                modifier = Modifier.size(RepDimens.Dp56),
                onClick = onDecrease,
            )
            Label(
                if (onValueChange == null) {
                    stringResource(R.string.setup_tap_to_adjust)
                } else {
                    stringResource(R.string.setup_drag_or_tap)
                },
                accent = true,
            )
            IconTileButton(
                icon = AddIcon,
                contentDescription = stringResource(R.string.cd_increase, label),
                modifier = Modifier.size(RepDimens.Dp56),
                onClick = onIncrease,
            )
        }
    }
}

@Composable
private fun ValueRuler(
    min: Int,
    max: Int,
    current: Int,
    majorInterval: Int,
    onValueChange: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var dragResidual by remember { mutableFloatStateOf(0f) }
    var rulerWidthPx by remember { mutableIntStateOf(0) }

    Canvas(
        modifier
            .onSizeChanged { rulerWidthPx = it.width }
            .draggable(
                enabled = onValueChange != null,
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    val tickSpacing = (rulerWidthPx / 18f).coerceAtLeast(1f)
                    dragResidual += delta
                    val steps = (dragResidual / tickSpacing).toInt()
                    if (steps != 0) {
                        onValueChange?.invoke((current - steps).coerceIn(min, max))
                        dragResidual -= steps * tickSpacing
                    }
                },
                onDragStopped = { dragResidual = 0f },
            ),
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val tickSpacing = size.width / 18f
        val visibleTicks = 18

        drawRect(
            Brush.horizontalGradient(
                listOf(
                    RepColors.SurfaceLowest.copy(alpha = 0.88f),
                    Color.Transparent,
                    RepColors.SurfaceLowest.copy(alpha = 0.88f),
                ),
            ),
        )
        drawLine(
            RepColors.Cyan.copy(alpha = 0.92f),
            Offset(centerX, 0f),
            Offset(centerX, size.height),
            strokeWidth = RepDimens.Dp2.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            RepColors.Volt.copy(alpha = 0.32f),
            Offset(0f, centerY),
            Offset(size.width, centerY),
            strokeWidth = RepDimens.Dp1.toPx(),
        )
        for (offset in -visibleTicks..visibleTicks) {
            val value = current + offset
            if (value !in min..max) continue

            val x = centerX + offset * tickSpacing
            val distance = abs(offset)
            val isMajor = value % majorInterval == 0
            val height = when {
                offset == 0 -> size.height * 0.62f
                isMajor -> size.height * 0.46f
                value % (majorInterval / 2).coerceAtLeast(1) == 0 -> size.height * 0.32f
                else -> size.height * 0.22f
            }
            val alpha = (1f - distance / visibleTicks.toFloat()).coerceIn(0.18f, 0.9f)
            val color = if (offset == 0) RepColors.Cyan else RepColors.OutlineStrong.copy(alpha = alpha)

            drawLine(
                color,
                Offset(x, centerY - height / 2f),
                Offset(x, centerY + height / 2f),
                strokeWidth = if (isMajor || offset == 0) RepDimens.Dp2.toPx() else RepDimens.Dp1.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun <T> UnitToggle(
    values: List<T>,
    selected: T,
    label: (T) -> String,
    onSelected: (T) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RepDimens.Pill))
            .background(RepColors.SurfaceHigh)
            .border(BorderStroke(RepDimens.Dp1, RepColors.Outline.copy(alpha = 0.45f)), RoundedCornerShape(RepDimens.Pill))
            .padding(RepDimens.Dp4),
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp4),
    ) {
        values.forEach { value ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(RepDimens.Dp42)
                    .clip(RoundedCornerShape(RepDimens.Pill))
                    .background(if (active) RepColors.SurfaceBright else Color.Transparent)
                    .border(
                        BorderStroke(RepDimens.Dp1, if (active) RepColors.OutlineStrong.copy(alpha = 0.55f) else Color.Transparent),
                        RoundedCornerShape(RepDimens.Pill),
                    )
                    .clickable(role = Role.Button) { onSelected(value) },
                contentAlignment = Alignment.Center,
            ) {
                Label(label(value), accent = active)
            }
        }
    }
}

@Composable
private fun SummaryGrid(
    profile: PersonalProfile,
    heightUnit: HeightUnit,
    weightUnit: WeightUnit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp18)) {
        Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14), modifier = Modifier.fillMaxWidth()) {
            SummaryMetric(stringResource(R.string.profile_gender), profile.gender?.displayLabel() ?: stringResource(R.string.setup_gender_skipped), Modifier.weight(1f))
            SummaryMetric(stringResource(R.string.profile_age), profile.age?.let { stringResource(R.string.setup_age_value, it) } ?: stringResource(R.string.setup_gender_skipped), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14), modifier = Modifier.fillMaxWidth()) {
            SummaryMetric(stringResource(R.string.profile_height), profile.height?.display(heightUnit) ?: stringResource(R.string.setup_gender_skipped), Modifier.weight(1f))
            SummaryMetric(stringResource(R.string.profile_weight), profile.weight?.display(weightUnit) ?: stringResource(R.string.setup_gender_skipped), Modifier.weight(1f))
        }
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val skipped = stringResource(R.string.setup_gender_skipped)
        Label(label)
        Spacer(Modifier.height(RepDimens.Dp4))
        Text(
            value,
            color = if (value == skipped) RepColors.OnVariant else RepColors.OnSurface,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun GenderSelection.displayLabel(): String {
    return when (this) {
        GenderSelection.Male -> stringResource(R.string.gender_male)
        GenderSelection.Female -> stringResource(R.string.gender_female)
        GenderSelection.NonBinary -> stringResource(R.string.gender_non_binary)
        GenderSelection.PreferNotToSay -> stringResource(R.string.gender_prefer_not_to_say)
    }
}

@Composable
private fun SkipAction(onClick: () -> Unit) {
    Text(
        stringResource(R.string.action_skip_for_now),
        color = RepColors.OnVariant,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .clip(RoundedCornerShape(RepDimens.Pill))
            .clickable(onClick = onClick)
            .padding(horizontal = RepDimens.Dp18, vertical = RepDimens.Dp10),
    )
}
