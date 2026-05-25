package com.repcount.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.CloseIcon
import com.repcount.app.ui.components.FastForwardIcon
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.StatusPill
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.formatClock
import kotlinx.coroutines.delay

@Composable
fun RestTimerScreen(
    config: WorkoutConfig,
    completedSetIndex: Int,
    completedReps: Int,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    var seconds by remember(completedSetIndex) { mutableIntStateOf(config.restSeconds) }

    LaunchedEffect(seconds) {
        if (seconds > 0) {
            delay(1_000)
            seconds -= 1
        } else {
            onContinue()
        }
    }

    AppFrame(
        title = "Workout Active",
        onBack = onBack,
        trailingIcon = CloseIcon,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(RepSpacing.Gutter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            StatusPill("Resting", accent = true)
            TimerRing(seconds = seconds, totalSeconds = config.restSeconds)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                HudPanel {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = RepColors.Cyan, modifier = Modifier.size(18.dp))
                        Label("Just Completed")
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Text("Barbell Squats - Set $completedSetIndex", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$completedReps", color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
                            Text(" reps", color = RepColors.OnVariant, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(bottom = 6.dp))
                        }
                    }
                }
                HudPanel(active = true) {
                    Label("Up Next", accent = true)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Barbell Squats - Set ${completedSetIndex + 1}", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                        Text("Target ${config.targetReps}", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GhostActionButton(
                    text = "30s",
                    icon = Icons.Filled.Add,
                    modifier = Modifier.weight(1f),
                    onClick = { seconds += 30 },
                )
                PrimaryActionButton(
                    text = "Skip Rest",
                    icon = FastForwardIcon,
                    modifier = Modifier.weight(2f),
                    onClick = onContinue,
                )
            }
        }
    }
}

@Composable
private fun TimerRing(seconds: Int, totalSeconds: Int) {
    Box(modifier = Modifier.size(286.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(RepColors.SurfaceHigh, style = Stroke(width = 5.dp.toPx()))
            drawArc(
                RepColors.Volt,
                startAngle = -90f,
                sweepAngle = (seconds / totalSeconds.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Label("Resting")
            Text(formatClock(seconds), color = RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
        }
    }
}
