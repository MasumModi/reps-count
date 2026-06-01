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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.repcount.app.R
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
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.exerciseLabel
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
    val exerciseName = exerciseLabel(config.exercise)
    val nextSetTargetReps = config.targetRepsForSet(completedSetIndex + 1)

    LaunchedEffect(seconds) {
        if (seconds > 0) {
            delay(1_000)
            seconds -= 1
        } else {
            onContinue()
        }
    }

    AppFrame(
        title = stringResource(R.string.rest_title),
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
            StatusPill(stringResource(R.string.rest_status), accent = true)
            TimerRing(seconds = seconds, totalSeconds = config.restSeconds)
            Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12), modifier = Modifier.fillMaxWidth()) {
                HudPanel {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = RepColors.Cyan, modifier = Modifier.size(RepDimens.Dp18))
                        Label(stringResource(R.string.rest_just_completed))
                    }
                    Spacer(Modifier.height(RepDimens.Dp10))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Text(stringResource(R.string.rest_completed_set, exerciseName, completedSetIndex), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(completedReps.toString(), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
                            Text(stringResource(R.string.rest_reps_suffix), color = RepColors.OnVariant, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(bottom = RepDimens.Dp6))
                        }
                    }
                }
                HudPanel(active = true) {
                    Label(stringResource(R.string.rest_up_next), accent = true)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.rest_completed_set, exerciseName, completedSetIndex + 1), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.rest_target, nextSetTargetReps), color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
                GhostActionButton(
                    text = stringResource(R.string.rest_30s),
                    icon = Icons.Filled.Add,
                    modifier = Modifier.weight(1f),
                    onClick = { seconds += 30 },
                )
                PrimaryActionButton(
                    text = stringResource(R.string.action_skip_rest),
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
    Box(modifier = Modifier.size(RepDimens.Dp286), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(RepColors.SurfaceHigh, style = Stroke(width = RepDimens.Dp5.toPx()))
            drawArc(
                RepColors.Volt,
                startAngle = -90f,
                sweepAngle = (seconds / totalSeconds.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = RepDimens.Dp9.toPx(), cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Label(stringResource(R.string.rest_status))
            Text(formatClock(seconds), color = RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
        }
    }
}
