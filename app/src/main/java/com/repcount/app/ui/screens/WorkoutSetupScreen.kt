package com.repcount.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.ui.components.AppFrame
import com.repcount.app.ui.components.AudioIcon
import com.repcount.app.ui.components.CameraIcon
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.GymBackdrop
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.SectionHeader
import com.repcount.app.ui.components.SettingSwitchRow
import com.repcount.app.ui.components.StartIcon
import com.repcount.app.ui.components.StepperModule
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing

@Composable
fun WorkoutSetupScreen(
    initialConfig: WorkoutConfig,
    onBack: () -> Unit,
    onStart: (WorkoutConfig) -> Unit,
) {
    var targetReps by remember { mutableIntStateOf(initialConfig.targetReps) }
    var targetSets by remember { mutableIntStateOf(initialConfig.targetSets) }
    var restSeconds by remember { mutableIntStateOf(initialConfig.restSeconds) }
    var audioCues by remember { mutableStateOf(initialConfig.audioCues) }

    AppFrame(
        title = "Setup Workout",
        onBack = onBack,
        trailingIcon = CameraIcon,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(RepSpacing.Gutter),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                SectionHeader("Select Exercise")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ExerciseTile("Squats", Icons.Filled.AccessibilityNew, selected = true)
                    ExerciseTile("Pushups", Icons.Filled.FitnessCenter, selected = false)
                    ExerciseTile("Lunges", Icons.AutoMirrored.Outlined.DirectionsWalk, selected = false)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    StepperModule(
                        label = "Target Reps",
                        value = targetReps,
                        icon = Icons.Filled.Repeat,
                        modifier = Modifier.weight(1f),
                        onMinus = { targetReps = (targetReps - 1).coerceAtLeast(1) },
                        onPlus = { targetReps = (targetReps + 1).coerceAtMost(50) },
                    )
                    StepperModule(
                        label = "Target Sets",
                        value = targetSets,
                        icon = Icons.Filled.Layers,
                        modifier = Modifier.weight(1f),
                        onMinus = { targetSets = (targetSets - 1).coerceAtLeast(1) },
                        onPlus = { targetSets = (targetSets + 1).coerceAtMost(10) },
                    )
                }
            }
            item {
                SectionHeader("Camera Alignment")
                Spacer(Modifier.height(12.dp))
                CameraAlignmentModule()
            }
            item {
                HudPanel {
                    SettingSwitchRow(
                        title = "Audio Cues",
                        subtitle = "Rep count & form tips",
                        icon = AudioIcon,
                        checked = audioCues,
                        onCheckedChange = { audioCues = it },
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Icon(Icons.Outlined.Timer, contentDescription = null, tint = RepColors.OnVariant, modifier = Modifier.size(28.dp))
                            Column {
                                Text("Rest Timer", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
                                Label("Between sets")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            GhostActionButton("-15", icon = Icons.Outlined.Timer, modifier = Modifier.width(76.dp), onClick = {
                                restSeconds = (restSeconds - 15).coerceAtLeast(15)
                            })
                            Text("${restSeconds}s", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            GhostActionButton("+15", icon = Icons.Outlined.Timer, modifier = Modifier.width(76.dp), onClick = {
                                restSeconds = (restSeconds + 15).coerceAtMost(180)
                            })
                        }
                    }
                }
            }
            item {
                PrimaryActionButton(
                    text = "Start AI Tracking",
                    icon = StartIcon,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onStart(
                            WorkoutConfig(
                                exercise = "Squats",
                                targetReps = targetReps,
                                targetSets = targetSets,
                                restSeconds = restSeconds,
                                audioCues = audioCues,
                            ),
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun ExerciseTile(
    title: String,
    icon: ImageVector,
    selected: Boolean,
) {
    Column(
        modifier = Modifier
            .width(132.dp)
            .height(132.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) RepColors.SurfaceHighest else RepColors.Surface)
            .border(1.dp, if (selected) RepColors.Volt else RepColors.Outline.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) RepColors.Volt.copy(alpha = 0.16f) else RepColors.SurfaceHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) RepColors.Volt else RepColors.OnVariant)
        }
        Column {
            Label("Exercise")
            Text(title, color = if (selected) RepColors.Volt else RepColors.OnSurface, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun CameraAlignmentModule() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
            .border(1.dp, RepColors.Outline.copy(alpha = 0.65f), RoundedCornerShape(8.dp)),
    ) {
        GymBackdrop(alpha = 0.62f)
        Canvas(Modifier.fillMaxSize()) {
            val inset = 28.dp.toPx()
            val length = 48.dp.toPx()
            val dashColor = RepColors.OnVariant.copy(alpha = 0.45f)
            val stroke = 2.dp.toPx()
            drawLine(dashColor, Offset(inset, inset), Offset(size.width - inset, inset), stroke)
            drawLine(dashColor, Offset(inset, size.height - inset), Offset(size.width - inset, size.height - inset), stroke)
            drawLine(dashColor, Offset(inset, inset), Offset(inset, size.height - inset), stroke)
            drawLine(dashColor, Offset(size.width - inset, inset), Offset(size.width - inset, size.height - inset), stroke)

            listOf(
                Offset(inset, inset) to Offset(inset + length, inset),
                Offset(inset, inset) to Offset(inset, inset + length),
                Offset(size.width - inset, inset) to Offset(size.width - inset - length, inset),
                Offset(size.width - inset, inset) to Offset(size.width - inset, inset + length),
                Offset(inset, size.height - inset) to Offset(inset + length, size.height - inset),
                Offset(inset, size.height - inset) to Offset(inset, size.height - inset - length),
                Offset(size.width - inset, size.height - inset) to Offset(size.width - inset - length, size.height - inset),
                Offset(size.width - inset, size.height - inset) to Offset(size.width - inset, size.height - inset - length),
            ).forEach { (start, end) ->
                drawLine(RepColors.Volt, start, end, strokeWidth = 4.dp.toPx(), cap = StrokeCap.Square)
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .clip(RoundedCornerShape(8.dp))
                .background(RepColors.SurfaceLowest.copy(alpha = 0.86f))
                .border(1.dp, RepColors.Outline.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(CameraIcon, contentDescription = null, tint = RepColors.Volt)
            Text("Position your phone", color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Label("Keep full body in frame")
        }
    }
}
