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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.repcount.app.R
import com.repcount.app.domain.workout.CompletedWorkout
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.data.WorkoutRepository
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.MetricTile
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.TelemetryBars
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.formatDuration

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
    var saved by remember(displayWorkout.endedAtMillis) { mutableStateOf(false) }

    LaunchedEffect(displayWorkout) {
        if (!saved && workout != null) {
            repository.saveWorkout(displayWorkout)
            saved = true
        }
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
                        label = stringResource(R.string.summary_total_reps),
                        value = displayWorkout.totalReps.toString(),
                        icon = Icons.Filled.FitnessCenter,
                        accent = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                HudPanel {
                    Label(stringResource(R.string.summary_calories_burned))
                    Text(stringResource(R.string.summary_calories, displayWorkout.calories), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(RepDimens.Dp8))
                    Label(stringResource(R.string.summary_vs_baseline), accent = true)
                }
            }
            item {
                HudPanel {
                    Label(stringResource(R.string.summary_consistency))
                    Spacer(Modifier.height(RepDimens.Dp18))
                    TelemetryBars(
                        values = displayWorkout.setReps.map {
                            it / displayWorkout.config.targetReps.toFloat().coerceAtLeast(1f)
                        }.ifEmpty { listOf(0.2f, 0.4f, 0.65f, 0.9f) },
                        activeIndex = displayWorkout.setReps.indices.maxByOrNull { displayWorkout.setReps[it] },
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
                    PrimaryActionButton(
                        text = primaryActionText ?: stringResource(R.string.action_done),
                        icon = Icons.Filled.Done,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = workout == null || saved,
                        onClick = onDone,
                    )
                    GhostActionButton(stringResource(R.string.action_share_to_social), Icons.Filled.IosShare, Modifier.fillMaxWidth()) {}
                }
            }
        }
    }
}
