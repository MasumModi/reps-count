package com.repcount.app.ui.screens

import com.repcount.app.ui.design.RepDimens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.repcount.app.R
import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.withAdjustedTotalReps
import com.repcount.app.data.WorkoutRepository
import com.repcount.app.ui.components.AddIcon
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.FireIcon
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.IconTileButton
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.MetricTile
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.RemoveIcon
import com.repcount.app.ui.components.StatusPill
import com.repcount.app.ui.components.TelemetryBars
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.formatDuration
import kotlinx.coroutines.launch

@Composable
fun SummaryScreen(
    workout: CompletedWorkout?,
    repository: WorkoutRepository,
    primaryActionText: String? = null,
    onDone: () -> Unit,
) {
    val displayWorkout = workout ?: CompletedWorkout(
        config = WorkoutConfig(),
        startedAtMillis = System.currentTimeMillis(),
        endedAtMillis = System.currentTimeMillis(),
        setReps = listOf(0),
    )
    val scope = rememberCoroutineScope()
    var adjustedTotalReps by remember(displayWorkout.startedAtMillis, displayWorkout.endedAtMillis) {
        mutableIntStateOf(displayWorkout.totalReps)
    }
    var saved by remember(displayWorkout.endedAtMillis) { mutableStateOf(false) }
    var saving by remember(displayWorkout.endedAtMillis) { mutableStateOf(false) }
    var saveFailed by remember(displayWorkout.endedAtMillis) { mutableStateOf(false) }
    val adjustedWorkout = remember(displayWorkout, adjustedTotalReps) {
        displayWorkout.withAdjustedTotalReps(adjustedTotalReps)
    }

    AppFrame(title = stringResource(R.string.summary_title)) {
        LazyColumn(
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(RepDimens.Dp18),
        ) {
            item {
                Text(stringResource(R.string.summary_headline), color = RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
                Text(stringResource(R.string.summary_body), color = RepColors.OnVariant, style = MaterialTheme.typography.titleMedium)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12), modifier = Modifier.fillMaxWidth()) {
                    MetricTile(
                        label = stringResource(R.string.summary_total_time),
                        value = formatDuration(displayWorkout.durationSeconds),
                        icon = Icons.Outlined.Timer,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = stringResource(R.string.summary_calories_burned),
                        value = adjustedWorkout.calories.toString(),
                        suffix = stringResource(R.string.summary_calories_unit),
                        icon = FireIcon,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                EditableRepMetricTile(
                    label = stringResource(R.string.summary_total_reps),
                    value = adjustedTotalReps,
                    modifier = Modifier.fillMaxWidth(),
                    onDecrease = {
                        adjustedTotalReps = (adjustedTotalReps - 1).coerceAtLeast(0)
                        saveFailed = false
                    },
                    onIncrease = {
                        adjustedTotalReps += 1
                        saveFailed = false
                    },
                )
            }
            item {
                HudPanel {
                    Label(stringResource(R.string.summary_consistency))
                    Spacer(Modifier.height(RepDimens.Dp18))
                    TelemetryBars(
                        values = adjustedWorkout.setReps.map {
                            it / adjustedWorkout.config.targetReps.toFloat().coerceAtLeast(1f)
                        }.ifEmpty { listOf(0.2f, 0.4f, 0.65f, 0.9f) },
                        activeIndex = adjustedWorkout.setReps.indices.maxByOrNull { adjustedWorkout.setReps[it] },
                        height = RepDimens.Dp178,
                    )
                    Spacer(Modifier.height(RepDimens.Dp10))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Label(stringResource(R.string.summary_start))
                        Label(stringResource(R.string.summary_peak), accent = true)
                        Label(stringResource(R.string.summary_end))
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12), modifier = Modifier.padding(top = RepDimens.Dp6)) {
                    if (saveFailed) {
                        StatusPill(text = stringResource(R.string.summary_save_failed), danger = true)
                    }
                    PrimaryActionButton(
                        text = primaryActionText ?: stringResource(R.string.action_done),
                        icon = Icons.Filled.Done,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !saving && !saved,
                        onClick = {
                            if (workout == null) {
                                onDone()
                                return@PrimaryActionButton
                            }
                            saving = true
                            saveFailed = false
                            scope.launch {
                                try {
                                    repository.saveWorkout(adjustedWorkout)
                                    saved = true
                                    onDone()
                                } catch (_: Throwable) {
                                    saving = false
                                    saveFailed = true
                                }
                            }
                        },
                    )
                    GhostActionButton(stringResource(R.string.action_share_to_social), Icons.Filled.IosShare, Modifier.fillMaxWidth()) {}
                }
            }
        }
    }
}

@Composable
private fun EditableRepMetricTile(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    HudPanel(modifier = modifier, active = true) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
            Icon(
                Icons.Filled.FitnessCenter,
                contentDescription = null,
                tint = RepColors.Volt,
                modifier = Modifier.size(RepDimens.Dp18),
            )
            Label(label, accent = true)
        }
        Spacer(Modifier.height(RepDimens.Dp8))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
            IconTileButton(
                icon = RemoveIcon,
                contentDescription = stringResource(R.string.cd_decrease, label),
                modifier = Modifier.size(RepDimens.Dp48),
                onClick = onDecrease,
            )
            Text(
                value.toString(),
                modifier = Modifier.weight(1f),
                color = RepColors.Volt,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
            )
            IconTileButton(
                icon = AddIcon,
                contentDescription = stringResource(R.string.cd_increase, label),
                modifier = Modifier.size(RepDimens.Dp48),
                selected = true,
                onClick = onIncrease,
            )
        }
    }
}
