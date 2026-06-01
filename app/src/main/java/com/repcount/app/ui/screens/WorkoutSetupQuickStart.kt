package com.repcount.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import com.repcount.app.R
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.ui.components.AddIcon
import com.repcount.app.ui.components.AudioIcon
import com.repcount.app.ui.components.CloseIcon
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.IconTileButton
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.RemoveIcon
import com.repcount.app.ui.components.SectionHeader
import com.repcount.app.ui.components.SettingSwitchRow
import com.repcount.app.ui.components.StartIcon
import com.repcount.app.ui.components.StepperModule
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing

internal fun LazyListScope.quickStartItems(
    filterOptions: List<ExerciseFilterOption>,
    selectedFilterKey: String,
    onFilterSelected: (String) -> Unit,
    exercises: List<WorkoutExercise>,
    selectedExercise: WorkoutExercise,
    onExerciseSelected: (WorkoutExercise) -> Unit,
    targetReps: Int,
    targetSets: Int,
    restSeconds: Int,
    audioCues: Boolean,
    onRepsChanged: (Int) -> Unit,
    onSetsChanged: (Int) -> Unit,
    onRestChanged: (Int) -> Unit,
    onAudioCuesChanged: (Boolean) -> Unit,
    canStart: Boolean,
    onGuideRequested: () -> Unit,
    onStart: () -> Unit,
) {
    item {
        SectionHeader(stringResource(R.string.workout_select_exercise))
        Spacer(Modifier.height(RepDimens.Dp12))
        FilterRow(
            filters = filterOptions,
            selectedKey = selectedFilterKey,
            onSelected = onFilterSelected,
        )
        Spacer(Modifier.height(RepDimens.Dp12))
        ExercisePickerRow(
            exercises = exercises,
            selectedExercise = selectedExercise,
            onExerciseSelected = onExerciseSelected,
        )
    }
    configItems(
        targetReps = targetReps,
        targetSets = targetSets,
        restSeconds = restSeconds,
        audioCues = audioCues,
        onRepsChanged = onRepsChanged,
        onSetsChanged = onSetsChanged,
        onRestChanged = onRestChanged,
        onAudioCuesChanged = onAudioCuesChanged,
    )
    item {
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
            GhostActionButton(
                text = stringResource(R.string.action_view_exercise_guide, selectedExercise.label()),
                icon = Icons.Filled.Info,
                modifier = Modifier.fillMaxWidth(),
                enabled = canStart,
                onClick = onGuideRequested,
            )
            PrimaryActionButton(
                text = stringResource(R.string.action_start_ai_tracking),
                icon = StartIcon,
                modifier = Modifier.fillMaxWidth(),
                enabled = canStart,
                onClick = onStart,
            )
        }
    }
}

@Composable
internal fun ExerciseGuideDialog(
    exercise: WorkoutExercise,
    onDismiss: () -> Unit,
) {
    val guideVisual = exercise.guideVisual()
    val contentDescription = stringResource(R.string.cd_exercise_guide_image, exercise.label())

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(RepDimens.Dp8))
                .background(RepColors.SurfaceLow)
                .border(
                    BorderStroke(RepDimens.Dp1, RepColors.OutlineStrong.copy(alpha = 0.55f)),
                    RoundedCornerShape(RepDimens.Dp8),
                )
                .padding(RepDimens.Dp8),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(RepDimens.Dp8))
                    .background(RepColors.SurfaceHighest),
                contentAlignment = Alignment.Center,
            ) {
                when (guideVisual) {
                    is ExerciseGuideVisual.Image -> {
                        Image(
                            painter = painterResource(guideVisual.resId),
                            contentDescription = contentDescription,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    }
                    ExerciseGuideVisual.FallbackIcon -> {
                        Icon(
                            imageVector = exerciseIcon(exercise),
                            contentDescription = contentDescription,
                            modifier = Modifier.size(RepDimens.Dp96),
                            tint = RepColors.Volt,
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(RepDimens.Dp8),
                ) {
                    IconTileButton(
                        icon = CloseIcon,
                        contentDescription = stringResource(R.string.cd_close),
                        modifier = Modifier.size(RepDimens.Dp48),
                        onClick = onDismiss,
                    )
                }
            }
        }
    }
}

internal fun LazyListScope.configItems(
    targetReps: Int,
    targetSets: Int,
    restSeconds: Int,
    audioCues: Boolean,
    onRepsChanged: (Int) -> Unit,
    onSetsChanged: (Int) -> Unit,
    onRestChanged: (Int) -> Unit,
    onAudioCuesChanged: (Boolean) -> Unit,
) {
    item {
        Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12), modifier = Modifier.fillMaxWidth()) {
            StepperModule(
                label = stringResource(R.string.workout_target_reps),
                value = targetReps,
                icon = Icons.Filled.Repeat,
                modifier = Modifier.weight(1f),
                onMinus = { onRepsChanged((targetReps - 1).coerceAtLeast(1)) },
                onPlus = { onRepsChanged((targetReps + 1).coerceAtMost(50)) },
            )
            StepperModule(
                label = stringResource(R.string.workout_target_sets),
                value = targetSets,
                icon = Icons.Filled.Layers,
                modifier = Modifier.weight(1f),
                onMinus = { onSetsChanged((targetSets - 1).coerceAtLeast(1)) },
                onPlus = { onSetsChanged((targetSets + 1).coerceAtMost(10)) },
            )
        }
    }
    item {
        HudPanel {
            SettingSwitchRow(
                title = stringResource(R.string.workout_audio_cues),
                subtitle = stringResource(R.string.workout_audio_cues_subtitle),
                icon = AudioIcon,
                checked = audioCues,
                onCheckedChange = onAudioCuesChanged,
            )
            Spacer(Modifier.height(RepDimens.Dp20))
            RestTimerRow(
                restSeconds = restSeconds,
                onRestChanged = onRestChanged,
            )
        }
    }
}

@Composable
internal fun FilterRow(
    filters: List<ExerciseFilterOption>,
    selectedKey: String,
    onSelected: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8),
    ) {
        filters.forEach { filter ->
            FilterChip(
                label = filter.label,
                selected = filter.key == selectedKey,
                onClick = { onSelected(filter.key) },
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(RepDimens.Pill))
            .background(if (selected) RepColors.Volt.copy(alpha = 0.14f) else RepColors.SurfaceLow)
            .border(
                BorderStroke(RepDimens.Dp1, if (selected) RepColors.Volt else RepColors.Outline.copy(alpha = 0.55f)),
                RoundedCornerShape(RepDimens.Pill),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = RepDimens.Dp14, vertical = RepDimens.Dp8),
        contentAlignment = Alignment.Center,
    ) {
        Label(label, accent = selected)
    }
}

@Composable
private fun ExercisePickerRow(
    exercises: List<WorkoutExercise>,
    selectedExercise: WorkoutExercise,
    onExerciseSelected: (WorkoutExercise) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12),
    ) {
        exercises.forEach { exercise ->
            ExerciseTile(
                exercise = exercise,
                selected = selectedExercise == exercise,
                enabled = exercise.aiTrackingSupported,
                onClick = { onExerciseSelected(exercise) },
            )
        }
    }
}

@Composable
internal fun ExerciseTile(
    exercise: WorkoutExercise,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(RepDimens.Dp132)
            .height(RepDimens.Dp132)
            .clip(RoundedCornerShape(RepDimens.Dp8))
            .clickable(enabled = enabled, onClick = onClick)
            .background(if (selected) RepColors.SurfaceHighest else RepColors.Surface.copy(alpha = if (enabled) 1f else 0.72f))
            .border(
                RepDimens.Dp1,
                when {
                    selected -> RepColors.Volt
                    enabled -> RepColors.Outline.copy(alpha = 0.55f)
                    else -> RepColors.Outline.copy(alpha = 0.28f)
                },
                RoundedCornerShape(RepDimens.Dp8),
            )
            .padding(RepDimens.Dp14),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .size(RepDimens.Dp48)
                .clip(RoundedCornerShape(RepDimens.Dp12))
                .background(if (selected) RepColors.Volt.copy(alpha = 0.16f) else RepColors.SurfaceHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                exerciseIcon(exercise),
                contentDescription = null,
                tint = when {
                    selected -> RepColors.Volt
                    enabled -> RepColors.OnVariant
                    else -> RepColors.OnVariant.copy(alpha = 0.45f)
                },
            )
        }
        Column {
            Label(if (enabled) exercise.categoryLabel() else stringResource(R.string.workout_tracking_soon))
            Text(
                exercise.label(),
                color = when {
                    selected -> RepColors.Volt
                    enabled -> RepColors.OnSurface
                    else -> RepColors.OnVariant
                },
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun RestTimerRow(
    restSeconds: Int,
    onRestChanged: (Int) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp14)) {
            Icon(Icons.Outlined.Timer, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(RepDimens.Dp28))
            Column {
                Text(stringResource(R.string.workout_rest_timer), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                Label(stringResource(R.string.workout_between_sets))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8), verticalAlignment = Alignment.CenterVertically) {
            IconTileButton(
                icon = RemoveIcon,
                contentDescription = stringResource(R.string.cd_decrease, stringResource(R.string.workout_rest_timer)),
                modifier = Modifier.size(RepDimens.Dp48),
                onClick = { onRestChanged((restSeconds - 15).coerceAtLeast(15)) },
            )
            Text(stringResource(R.string.workout_rest_seconds, restSeconds), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            IconTileButton(
                icon = AddIcon,
                contentDescription = stringResource(R.string.cd_increase, stringResource(R.string.workout_rest_timer)),
                modifier = Modifier.size(RepDimens.Dp48),
                onClick = { onRestChanged((restSeconds + 15).coerceAtMost(180)) },
            )
        }
    }
}
