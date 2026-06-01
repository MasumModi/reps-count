package com.repcount.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.repcount.app.R
import com.repcount.app.domain.workout.RoutineExerciseConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.workout.WorkoutRoutine
import com.repcount.app.domain.workout.WorkoutRoutineValidator
import com.repcount.app.ui.components.AddIcon
import com.repcount.app.ui.components.EmptyState
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.IconTileButton
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.RemoveIcon
import com.repcount.app.ui.components.SectionHeader
import com.repcount.app.ui.components.StartIcon
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.exerciseLabel

internal fun LazyListScope.routineItems(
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
            Text(exerciseLabel(config.exercise), color = RepColors.OnSurface, style = MaterialTheme.typography.bodyMedium)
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
                Text(exerciseLabel(config.exercise), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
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
