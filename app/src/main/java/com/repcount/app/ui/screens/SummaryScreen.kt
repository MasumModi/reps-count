package com.repcount.app.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

    AppFrame(title = "Workout Complete") {
        LazyColumn(
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Text("Workout Complete!", color = RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
                Text("Crushed it. Your data is saved locally.", color = RepColors.OnVariant, style = MaterialTheme.typography.titleMedium)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricTile(
                        label = "Total Time",
                        value = formatDuration(displayWorkout.durationSeconds),
                        icon = Icons.Outlined.Timer,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "Total Reps",
                        value = displayWorkout.totalReps.toString(),
                        icon = Icons.Filled.FitnessCenter,
                        accent = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                HudPanel {
                    Label("Calories Burned")
                    Text("${displayWorkout.calories} kcal", color = RepColors.OnSurface, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Label("+12% vs. baseline", accent = true)
                }
            }
            item {
                HudPanel {
                    Label("Consistency")
                    Spacer(Modifier.height(18.dp))
                    TelemetryBars(
                        values = displayWorkout.setReps.map {
                            it / displayWorkout.config.targetReps.toFloat().coerceAtLeast(1f)
                        }.ifEmpty { listOf(0.2f, 0.4f, 0.65f, 0.9f) },
                        activeIndex = displayWorkout.setReps.indices.maxByOrNull { displayWorkout.setReps[it] },
                        height = 178.dp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Label("Start")
                        Label("Peak", accent = true)
                        Label("End")
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 6.dp)) {
                    PrimaryActionButton("Done", Icons.Filled.Done, Modifier.fillMaxWidth(), onClick = onDone)
                    GhostActionButton("Share to Social", Icons.Filled.IosShare, Modifier.fillMaxWidth()) {}
                }
            }
        }
    }
}
