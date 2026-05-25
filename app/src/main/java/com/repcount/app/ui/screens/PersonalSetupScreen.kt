package com.repcount.app.ui.screens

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                title = "Step ${step.number} of 5",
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
        title = "Tell us about you",
        body = "This helps RepCount tune workout estimates and tracking feedback.",
        actions = {
            PrimaryActionButton(
                text = "Next",
                icon = ForwardIcon,
                enabled = selected != null,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext,
            )
            SkipAction(onClick = onSkip)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GenderOptionCard(
                label = GenderSelection.Male.label,
                selected = selected == GenderSelection.Male,
                icon = ProfileIcon,
                onClick = { onSelected(GenderSelection.Male) },
            )
            GenderOptionCard(
                label = GenderSelection.Female.label,
                selected = selected == GenderSelection.Female,
                icon = ProfileIcon,
                onClick = { onSelected(GenderSelection.Female) },
            )
            GenderOptionCard(
                label = GenderSelection.NonBinary.label,
                selected = selected == GenderSelection.NonBinary,
                icon = InsightsIcon,
                onClick = { onSelected(GenderSelection.NonBinary) },
            )
            GenderOptionCard(
                label = GenderSelection.PreferNotToSay.label,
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
        title = "What's your age?",
        body = "This helps us calibrate your performance baseline.",
        actions = {
            PrimaryActionButton(
                text = "Next",
                icon = ForwardIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext,
            )
            SkipAction(onClick = onSkip)
        },
    ) {
        NumericSelectorPanel(
            label = "Age",
            value = age.toString(),
            unit = "YRS",
            rangeLabel = "${PersonalProfileRules.ageRange.first}-${PersonalProfileRules.ageRange.last}",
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
        title = "Your height",
        body = "Used to scale movement tracking and body-position feedback.",
        actions = {
            PrimaryActionButton(
                text = "Next",
                icon = ForwardIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext,
            )
            SkipAction(onClick = onSkip)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            UnitToggle(
                values = HeightUnit.entries,
                selected = unit,
                label = { it.label },
                onSelected = onUnitChange,
            )
            NumericSelectorPanel(
                label = "Height",
                value = when (unit) {
                    HeightUnit.Imperial -> "${height.feet}' ${height.inches}\""
                    HeightUnit.Metric -> height.centimeters.toString()
                },
                unit = if (unit == HeightUnit.Metric) "CM" else "",
                rangeLabel = if (unit == HeightUnit.Metric) {
                    "${PersonalProfileRules.heightCentimetersRange.first}-${PersonalProfileRules.heightCentimetersRange.last} cm"
                } else {
                    "4'0\"-7'0\""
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
        title = "Your weight",
        body = "Used to estimate calorie burn and training load during sessions.",
        actions = {
            PrimaryActionButton(
                text = "Next",
                icon = ForwardIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onNext,
            )
            SkipAction(onClick = onSkip)
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            UnitToggle(
                values = WeightUnit.entries,
                selected = unit,
                label = { it.label },
                onSelected = onUnitChange,
            )
            NumericSelectorPanel(
                label = "Weight",
                value = when (unit) {
                    WeightUnit.Pounds -> currentValue.toString()
                    WeightUnit.Kilograms -> currentValue.toString()
                },
                unit = unit.label.uppercase(),
                rangeLabel = if (unit == WeightUnit.Kilograms) {
                    "${PersonalProfileRules.weightKilogramsRange.first}-${PersonalProfileRules.weightKilogramsRange.last} kg"
                } else {
                    "${PersonalProfileRules.weightPoundsRange.first}-${PersonalProfileRules.weightPoundsRange.last} lb"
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
        title = "Profile ready",
        body = if (profile == PersonalProfile()) {
            "You can add your baseline later from profile settings."
        } else {
            "Your biometric baseline is set."
        },
        actions = {
            PrimaryActionButton(
                text = "Start RepCount",
                icon = CheckIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onStart,
            )
            GhostActionButton(
                text = "Edit details",
                icon = ProfileIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onEdit,
            )
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(RepColors.Volt.copy(alpha = 0.14f), CircleShape)
                    .border(BorderStroke(1.dp, RepColors.Volt.copy(alpha = 0.35f)), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(CheckIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(48.dp))
            }
            HudPanel(modifier = Modifier.fillMaxWidth()) {
                SummaryGrid(profile = profile, heightUnit = heightUnit, weightUnit = weightUnit)
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(BorderStroke(1.dp, RepColors.Outline.copy(alpha = 0.45f)), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(8.dp).background(RepColors.Volt, CircleShape))
                        Label("System calibrated", accent = true)
                    }
                    Icon(InsightsIcon, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(18.dp))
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
            .padding(horizontal = RepSpacing.Gutter, vertical = 24.dp),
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
            Spacer(Modifier.height(10.dp))
            Text(
                body,
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(0.92f),
            )
            Spacer(Modifier.height(28.dp))
            content()
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
            .height(if (compact) 72.dp else 92.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) RepColors.SurfaceLow else RepColors.SurfaceLowest)
            .border(
                BorderStroke(1.dp, if (selected) RepColors.Volt else RepColors.Outline.copy(alpha = 0.55f)),
                RoundedCornerShape(8.dp),
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 44.dp else 56.dp)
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
        Spacer(Modifier.height(22.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 132.dp),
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
                    .height(132.dp),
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
                    Spacer(Modifier.width(8.dp))
                    Text(
                        unit,
                        color = RepColors.OnVariant,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTileButton(
                icon = RemoveIcon,
                contentDescription = "Decrease $label",
                modifier = Modifier.size(56.dp),
                onClick = onDecrease,
            )
            Label(if (onValueChange == null) "Tap to adjust" else "Drag or tap", accent = true)
            IconTileButton(
                icon = AddIcon,
                contentDescription = "Increase $label",
                modifier = Modifier.size(56.dp),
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
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            RepColors.Volt.copy(alpha = 0.32f),
            Offset(0f, centerY),
            Offset(size.width, centerY),
            strokeWidth = 1.dp.toPx(),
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
                strokeWidth = if (isMajor || offset == 0) 2.dp.toPx() else 1.dp.toPx(),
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
            .clip(RoundedCornerShape(999.dp))
            .background(RepColors.SurfaceHigh)
            .border(BorderStroke(1.dp, RepColors.Outline.copy(alpha = 0.45f)), RoundedCornerShape(999.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        values.forEach { value ->
            val active = value == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (active) RepColors.SurfaceBright else Color.Transparent)
                    .border(
                        BorderStroke(1.dp, if (active) RepColors.OutlineStrong.copy(alpha = 0.55f) else Color.Transparent),
                        RoundedCornerShape(999.dp),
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
    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            SummaryMetric("Gender", profile.gender?.label ?: "Skipped", Modifier.weight(1f))
            SummaryMetric("Age", profile.age?.let { "$it yrs" } ?: "Skipped", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
            SummaryMetric("Height", profile.height?.display(heightUnit) ?: "Skipped", Modifier.weight(1f))
            SummaryMetric("Weight", profile.weight?.display(weightUnit) ?: "Skipped", Modifier.weight(1f))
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
        Label(label)
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            color = if (value == "Skipped") RepColors.OnVariant else RepColors.OnSurface,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SkipAction(onClick: () -> Unit) {
    Text(
        "SKIP FOR NOW",
        color = RepColors.OnVariant,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    )
}
