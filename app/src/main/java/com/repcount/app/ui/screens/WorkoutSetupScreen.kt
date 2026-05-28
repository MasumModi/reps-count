package com.repcount.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import com.repcount.app.R
import com.repcount.app.domain.workout.ExerciseCatalog
import com.repcount.app.domain.workout.ExerciseCategory
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutRoutineValidator
import com.repcount.app.ui.components.AddIcon
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.AudioIcon
import com.repcount.app.ui.components.CloseIcon
import com.repcount.app.ui.components.EmptyState
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.IconTileButton
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.NavItem
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.RemoveIcon
import com.repcount.app.ui.components.SectionHeader
import com.repcount.app.ui.components.SegmentedFilter
import com.repcount.app.ui.components.SettingSwitchRow
import com.repcount.app.ui.components.StartIcon
import com.repcount.app.ui.components.StepperModule
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing

private const val AllFilterKey = "all"

private enum class WorkoutSetupMode {
    QuickStart,
    Routines,
}

private data class ExerciseFilterOption(
    val key: String,
    val label: String,
)

@Composable
fun WorkoutSetupScreen(
    initialConfig: WorkoutConfig,
    routines: List<WorkoutRoutine>,
    onStart: (WorkoutConfig) -> Unit,
    onSaveRoutine: (WorkoutRoutine) -> Unit,
    onDeleteRoutine: (WorkoutRoutine) -> Unit,
    onStartRoutine: (WorkoutRoutine) -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit,
    onProfile: () -> Unit,
) {
    var mode by remember { mutableStateOf(WorkoutSetupMode.QuickStart) }
    var targetReps by remember { mutableIntStateOf(initialConfig.targetReps) }
    var targetSets by remember { mutableIntStateOf(initialConfig.targetSets) }
    var restSeconds by remember { mutableIntStateOf(initialConfig.restSeconds) }
    var audioCues by remember { mutableStateOf(initialConfig.audioCues) }
    var selectedExercise by remember(initialConfig.exercise) {
        mutableStateOf(WorkoutExercise.fromDisplayName(initialConfig.exercise))
    }
    var selectedFilterKey by remember { mutableStateOf(AllFilterKey) }
    var routineFilterKey by remember { mutableStateOf(AllFilterKey) }
    var routineName by remember { mutableStateOf("") }
    var draftExercises by remember { mutableStateOf(emptyList<RoutineExerciseConfig>()) }
    var guideExercise by remember { mutableStateOf<WorkoutExercise?>(null) }

    val modeValues = listOf(
        stringResource(R.string.workout_tab_quick_start),
        stringResource(R.string.workout_tab_my_routines),
    )
    val selectedMode = when (mode) {
        WorkoutSetupMode.QuickStart -> modeValues.first()
        WorkoutSetupMode.Routines -> modeValues.last()
    }
    val filterOptions = exerciseFilterOptions()
    val filteredExercises = filteredExercises(selectedFilterKey)
    val routineFilteredExercises = filteredExercises(routineFilterKey)
    val selectedExerciseVisible = selectedExercise in filteredExercises && selectedExercise.aiTrackingSupported

    AppFrame(
        title = stringResource(R.string.workout_setup_title),
        trailingIcon = null,
        activeNav = NavItem.Workout,
        onHome = onHome,
        onHistory = onHistory,
        onWorkout = {},
        onProfile = onProfile,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp20),
        ) {
            item {
                SegmentedFilter(
                    values = modeValues,
                    selected = selectedMode,
                    onSelected = { selected ->
                        mode = if (selected == modeValues.first()) WorkoutSetupMode.QuickStart else WorkoutSetupMode.Routines
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (mode == WorkoutSetupMode.QuickStart) {
                quickStartItems(
                    filterOptions = filterOptions,
                    selectedFilterKey = selectedFilterKey,
                    onFilterSelected = { filterKey ->
                        selectedFilterKey = filterKey
                        val supportedExercises = filteredExercises(filterKey).filter { it.aiTrackingSupported }
                        if (selectedExercise !in supportedExercises && supportedExercises.isNotEmpty()) {
                            selectedExercise = supportedExercises.first()
                        }
                    },
                    exercises = filteredExercises,
                    selectedExercise = selectedExercise,
                    onExerciseSelected = { selectedExercise = it },
                    targetReps = targetReps,
                    targetSets = targetSets,
                    restSeconds = restSeconds,
                    audioCues = audioCues,
                    onRepsChanged = { targetReps = it },
                    onSetsChanged = { targetSets = it },
                    onRestChanged = { restSeconds = it },
                    onAudioCuesChanged = { audioCues = it },
                    canStart = selectedExerciseVisible,
                    onGuideRequested = { guideExercise = selectedExercise },
                    onStart = {
                        onStart(
                            WorkoutConfig(
                                exercise = selectedExercise.displayName,
                                targetReps = targetReps,
                                targetSets = targetSets,
                                restSeconds = restSeconds,
                                audioCues = audioCues,
                            ),
                        )
                    },
                )
            } else {
                routineItems(
                    routines = routines,
                    routineName = routineName,
                    onRoutineNameChanged = { routineName = it },
                    draftExercises = draftExercises,
                    onDraftExercisesChanged = { draftExercises = it },
                    filterOptions = filterOptions,
                    selectedFilterKey = routineFilterKey,
                    onFilterSelected = { routineFilterKey = it },
                    exercises = routineFilteredExercises,
                    audioCues = audioCues,
                    targetReps = targetReps,
                    targetSets = targetSets,
                    restSeconds = restSeconds,
                    onSaveRoutine = {
                        val routine = WorkoutRoutine(
                            name = routineName,
                            audioCues = audioCues,
                            exercises = draftExercises,
                        )
                        if (WorkoutRoutineValidator.validate(routine).isValid) {
                            onSaveRoutine(routine)
                            routineName = ""
                            draftExercises = emptyList()
                        }
                    },
                    onDeleteRoutine = onDeleteRoutine,
                    onStartRoutine = onStartRoutine,
                )
            }
        }
    }

    guideExercise?.let { exercise ->
        ExerciseGuideDialog(
            exercise = exercise,
            onDismiss = { guideExercise = null },
        )
    }
}

private fun LazyListScope.quickStartItems(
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
private fun ExerciseGuideDialog(
    exercise: WorkoutExercise,
    onDismiss: () -> Unit,
) {
    val imageRes = exercise.guideImageRes()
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
                if (imageRes != null) {
                    Image(
                        painter = painterResource(imageRes),
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        imageVector = exerciseIcon(exercise),
                        contentDescription = contentDescription,
                        modifier = Modifier.size(RepDimens.Dp96),
                        tint = RepColors.Volt,
                    )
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

internal fun WorkoutExercise.guideImageRes(): Int? {
    return when (this) {
        WorkoutExercise.Squats -> R.drawable.howto_squats
        WorkoutExercise.PushUps -> R.drawable.howto_push_ups
        WorkoutExercise.SupermanRaises -> R.drawable.howto_superman_raises
        WorkoutExercise.ShoulderTaps -> R.drawable.howto_shoulder_taps
        WorkoutExercise.TricepsDips -> R.drawable.howto_triceps_dips
        WorkoutExercise.SitUps -> R.drawable.howto_seat_ups
        else -> null
    }
}

private fun LazyListScope.configItems(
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

private fun LazyListScope.routineItems(
    routines: List<WorkoutRoutine>,
    routineName: String,
    onRoutineNameChanged: (String) -> Unit,
    draftExercises: List<RoutineExerciseConfig>,
    onDraftExercisesChanged: (List<RoutineExerciseConfig>) -> Unit,
    filterOptions: List<ExerciseFilterOption>,
    selectedFilterKey: String,
    onFilterSelected: (String) -> Unit,
    exercises: List<WorkoutExercise>,
    audioCues: Boolean,
    targetReps: Int,
    targetSets: Int,
    restSeconds: Int,
    onSaveRoutine: () -> Unit,
    onDeleteRoutine: (WorkoutRoutine) -> Unit,
    onStartRoutine: (WorkoutRoutine) -> Unit,
) {
    item {
        SectionHeader(stringResource(R.string.workout_my_routines))
        Spacer(Modifier.height(RepDimens.Dp12))
        if (routines.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.workout_routines_empty_title),
                body = stringResource(R.string.workout_routines_empty_body),
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
                routines.forEach { routine ->
                    RoutineCard(
                        routine = routine,
                        onStart = { onStartRoutine(routine) },
                        onDelete = { onDeleteRoutine(routine) },
                    )
                }
            }
        }
    }
    item {
        RoutineBuilder(
            routineName = routineName,
            onRoutineNameChanged = onRoutineNameChanged,
            draftExercises = draftExercises,
            onDraftExercisesChanged = onDraftExercisesChanged,
            filterOptions = filterOptions,
            selectedFilterKey = selectedFilterKey,
            onFilterSelected = onFilterSelected,
            exercises = exercises,
            audioCues = audioCues,
            targetReps = targetReps,
            targetSets = targetSets,
            restSeconds = restSeconds,
            onSaveRoutine = onSaveRoutine,
        )
    }
}

@Composable
private fun FilterRow(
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
private fun ExerciseTile(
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

@Composable
private fun RoutineCard(
    routine: WorkoutRoutine,
    onStart: () -> Unit,
    onDelete: () -> Unit,
) {
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = RepColors.SurfaceLow,
            title = {
                Text(stringResource(R.string.workout_delete_routine_title), color = RepColors.OnSurface)
            },
            text = {
                Text(stringResource(R.string.workout_delete_routine_body, routine.name), color = RepColors.OnVariant)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                ) {
                    Text(stringResource(R.string.action_delete), color = RepColors.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(stringResource(R.string.action_cancel), color = RepColors.OnSurface)
                }
            },
        )
    }

    HudPanel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(RepDimens.Dp4)) {
                Text(routine.name, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                Label(
                    pluralStringResource(
                        R.plurals.workout_routine_exercise_count,
                        routine.exercises.size,
                        routine.exercises.size,
                    ),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8), verticalAlignment = Alignment.CenterVertically) {
                IconTileButton(
                    icon = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.cd_delete_routine, routine.name),
                    modifier = Modifier.size(RepDimens.Dp48),
                    danger = true,
                    onClick = { confirmDelete = true },
                )
                IconTileButton(
                    icon = StartIcon,
                    contentDescription = stringResource(R.string.action_start_routine),
                    modifier = Modifier.size(RepDimens.Dp48),
                    selected = true,
                    onClick = onStart,
                )
            }
        }
        Spacer(Modifier.height(RepDimens.Dp12))
        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
            routine.exercises.forEachIndexed { index, exercise ->
                RoutineExerciseSummary(index = index, config = exercise)
            }
        }
    }
}

@Composable
private fun RoutineExerciseSummary(
    index: Int,
    config: RoutineExerciseConfig,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10)) {
            Label((index + 1).toString(), accent = true)
            Text(config.exercise.label(), color = RepColors.OnSurface, style = MaterialTheme.typography.bodyMedium)
        }
        Label(stringResource(R.string.workout_routine_target_summary, config.targetSets, config.targetReps))
    }
}

@Composable
private fun RoutineBuilder(
    routineName: String,
    onRoutineNameChanged: (String) -> Unit,
    draftExercises: List<RoutineExerciseConfig>,
    onDraftExercisesChanged: (List<RoutineExerciseConfig>) -> Unit,
    filterOptions: List<ExerciseFilterOption>,
    selectedFilterKey: String,
    onFilterSelected: (String) -> Unit,
    exercises: List<WorkoutExercise>,
    audioCues: Boolean,
    targetReps: Int,
    targetSets: Int,
    restSeconds: Int,
    onSaveRoutine: () -> Unit,
) {
    val draftRoutine = WorkoutRoutine(
        name = routineName,
        audioCues = audioCues,
        exercises = draftExercises,
    )
    val validation = WorkoutRoutineValidator.validate(draftRoutine)

    HudPanel {
        SectionHeader(stringResource(R.string.workout_create_routine))
        Spacer(Modifier.height(RepDimens.Dp12))
        OutlinedTextField(
            value = routineName,
            onValueChange = onRoutineNameChanged,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(stringResource(R.string.workout_routine_name)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedTextColor = RepColors.OnSurface,
                unfocusedTextColor = RepColors.OnSurface,
                focusedLabelColor = RepColors.Volt,
                unfocusedLabelColor = RepColors.OnVariant,
                focusedBorderColor = RepColors.Volt,
                unfocusedBorderColor = RepColors.Outline,
                cursorColor = RepColors.Volt,
            ),
        )
        Spacer(Modifier.height(RepDimens.Dp18))
        SectionHeader(stringResource(R.string.workout_add_exercise))
        Spacer(Modifier.height(RepDimens.Dp12))
        FilterRow(
            filters = filterOptions,
            selectedKey = selectedFilterKey,
            onSelected = onFilterSelected,
        )
        Spacer(Modifier.height(RepDimens.Dp12))
        ExerciseAddRow(
            exercises = exercises,
            onExerciseAdded = { exercise ->
                if (exercise.aiTrackingSupported) {
                    onDraftExercisesChanged(
                        draftExercises + RoutineExerciseConfig(
                            exerciseId = exercise.id,
                            targetReps = targetReps,
                            targetSets = targetSets,
                            restSeconds = restSeconds,
                        ),
                    )
                }
            },
        )
        Spacer(Modifier.height(RepDimens.Dp18))
        SectionHeader(stringResource(R.string.workout_routine_sequence))
        Spacer(Modifier.height(RepDimens.Dp12))
        if (draftExercises.isEmpty()) {
            Label(stringResource(R.string.workout_routine_empty_builder))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
                draftExercises.forEachIndexed { index, config ->
                    DraftRoutineExerciseRow(
                        index = index,
                        config = config,
                        onUpdate = { updated ->
                            onDraftExercisesChanged(draftExercises.updated(index, updated))
                        },
                        onRemove = {
                            onDraftExercisesChanged(draftExercises.filterIndexed { itemIndex, _ -> itemIndex != index })
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(RepDimens.Dp18))
        PrimaryActionButton(
            text = stringResource(R.string.action_save_routine),
            icon = Icons.Filled.Save,
            modifier = Modifier.fillMaxWidth(),
            enabled = validation.isValid,
            onClick = onSaveRoutine,
        )
    }
}

@Composable
private fun DraftRoutineExerciseRow(
    index: Int,
    config: RoutineExerciseConfig,
    onUpdate: (RoutineExerciseConfig) -> Unit,
    onRemove: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = RepDimens.Dp4),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp10)) {
                Label((index + 1).toString(), accent = true)
                Text(config.exercise.label(), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
            }
            IconTileButton(
                icon = Icons.Filled.Delete,
                contentDescription = stringResource(R.string.cd_remove_exercise),
                modifier = Modifier.size(RepDimens.Dp48),
                danger = true,
                onClick = onRemove,
            )
        }
        Spacer(Modifier.height(RepDimens.Dp12))
        RoutineTargetControl(
            label = stringResource(R.string.workout_target_reps),
            value = config.targetReps,
            onMinus = { onUpdate(config.copy(targetReps = (config.targetReps - 1).coerceAtLeast(1))) },
            onPlus = { onUpdate(config.copy(targetReps = (config.targetReps + 1).coerceAtMost(50))) },
        )
        Spacer(Modifier.height(RepDimens.Dp8))
        RoutineTargetControl(
            label = stringResource(R.string.workout_target_sets),
            value = config.targetSets,
            onMinus = { onUpdate(config.copy(targetSets = (config.targetSets - 1).coerceAtLeast(1))) },
            onPlus = { onUpdate(config.copy(targetSets = (config.targetSets + 1).coerceAtMost(10))) },
        )
        Spacer(Modifier.height(RepDimens.Dp8))
        RoutineTargetControl(
            label = stringResource(R.string.workout_rest_timer),
            value = config.restSeconds,
            valueText = stringResource(R.string.workout_rest_seconds, config.restSeconds),
            onMinus = { onUpdate(config.copy(restSeconds = (config.restSeconds - 15).coerceAtLeast(15))) },
            onPlus = { onUpdate(config.copy(restSeconds = (config.restSeconds + 15).coerceAtMost(180))) },
        )
    }
}

@Composable
private fun ExerciseAddRow(
    exercises: List<WorkoutExercise>,
    onExerciseAdded: (WorkoutExercise) -> Unit,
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
                selected = false,
                enabled = exercise.aiTrackingSupported,
                onClick = { onExerciseAdded(exercise) },
            )
        }
    }
}

@Composable
private fun RoutineTargetControl(
    label: String,
    value: Int,
    valueText: String = value.toString(),
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Label(label)
        Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8), verticalAlignment = Alignment.CenterVertically) {
            IconTileButton(
                icon = RemoveIcon,
                contentDescription = stringResource(R.string.cd_decrease, label),
                modifier = Modifier.size(RepDimens.Dp48),
                onClick = onMinus,
            )
            Text(valueText, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            IconTileButton(
                icon = AddIcon,
                contentDescription = stringResource(R.string.cd_increase, label),
                modifier = Modifier.size(RepDimens.Dp48),
                onClick = onPlus,
            )
        }
    }
}

@Composable
private fun exerciseFilterOptions(): List<ExerciseFilterOption> {
    val options = mutableListOf(ExerciseFilterOption(AllFilterKey, stringResource(R.string.workout_filter_all)))
    ExerciseCatalog.availableCategories().forEach { category ->
        options += ExerciseFilterOption("category:${category.name}", category.label())
    }
    return options
}

private fun filteredExercises(selectedFilterKey: String): List<WorkoutExercise> {
    if (selectedFilterKey == AllFilterKey) {
        return ExerciseCatalog.exercises
    }
    val category = selectedFilterKey.removePrefix("category:").takeIf { it != selectedFilterKey }?.let {
        ExerciseCategory.valueOf(it)
    }
    return ExerciseCatalog.filterExercises(category = category)
}

private fun List<RoutineExerciseConfig>.updated(
    index: Int,
    value: RoutineExerciseConfig,
): List<RoutineExerciseConfig> {
    return mapIndexed { itemIndex, item -> if (itemIndex == index) value else item }
}

private fun exerciseIcon(exercise: WorkoutExercise): ImageVector {
    return when (exercise.category) {
        ExerciseCategory.Legs -> Icons.Filled.AccessibilityNew
        ExerciseCategory.Chest,
        ExerciseCategory.Shoulders,
        ExerciseCategory.Arms,
        -> Icons.Filled.SportsGymnastics
        ExerciseCategory.Back,
        ExerciseCategory.Core,
        -> Icons.Filled.FitnessCenter
    }
}

@Composable
private fun WorkoutExercise.label(): String {
    return when (this) {
        WorkoutExercise.Squats -> stringResource(R.string.exercise_squats)
        WorkoutExercise.Lunges -> stringResource(R.string.exercise_lunges)
        WorkoutExercise.ReverseLunges -> stringResource(R.string.exercise_reverse_lunges)
        WorkoutExercise.SplitSquats -> stringResource(R.string.exercise_split_squats)
        WorkoutExercise.PushUps -> stringResource(R.string.exercise_pushups)
        WorkoutExercise.KneePushUps -> stringResource(R.string.exercise_knee_pushups)
        WorkoutExercise.InclinePushUps -> stringResource(R.string.exercise_incline_pushups)
        WorkoutExercise.WidePushUps -> stringResource(R.string.exercise_wide_pushups)
        WorkoutExercise.PullUps -> stringResource(R.string.exercise_pullups)
        WorkoutExercise.SupermanRaises -> stringResource(R.string.exercise_superman_raises)
        WorkoutExercise.BackExtensions -> stringResource(R.string.exercise_back_extensions)
        WorkoutExercise.PikePushUps -> stringResource(R.string.exercise_pike_pushups)
        WorkoutExercise.ShoulderTaps -> stringResource(R.string.exercise_shoulder_taps)
        WorkoutExercise.WallShoulderTaps -> stringResource(R.string.exercise_wall_shoulder_taps)
        WorkoutExercise.TricepsDips -> stringResource(R.string.exercise_triceps_dips)
        WorkoutExercise.DiamondPushUps -> stringResource(R.string.exercise_diamond_pushups)
        WorkoutExercise.PlankUpDowns -> stringResource(R.string.exercise_plank_up_downs)
        WorkoutExercise.SitUps -> stringResource(R.string.exercise_situps)
        WorkoutExercise.Crunches -> stringResource(R.string.exercise_crunches)
        WorkoutExercise.LegRaises -> stringResource(R.string.exercise_leg_raises)
        WorkoutExercise.MountainClimbers -> stringResource(R.string.exercise_mountain_climbers)
    }
}

@Composable
private fun WorkoutExercise.categoryLabel(): String {
    return category.label()
}

@Composable
private fun ExerciseCategory.label(): String {
    return when (this) {
        ExerciseCategory.Legs -> stringResource(R.string.workout_filter_legs)
        ExerciseCategory.Chest -> stringResource(R.string.workout_filter_chest)
        ExerciseCategory.Back -> stringResource(R.string.workout_filter_back)
        ExerciseCategory.Shoulders -> stringResource(R.string.workout_filter_shoulders)
        ExerciseCategory.Arms -> stringResource(R.string.workout_filter_arms)
        ExerciseCategory.Core -> stringResource(R.string.workout_filter_core)
    }
}
