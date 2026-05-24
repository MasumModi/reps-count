package com.repcount.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.repcount.app.data.WorkoutConfig
import com.repcount.app.tracking.BodyPose
import com.repcount.app.tracking.PoseMetrics
import com.repcount.app.tracking.RepCounterOutput
import com.repcount.app.tracking.SquatRepCounter
import com.repcount.app.ui.components.CameraIcon
import com.repcount.app.ui.components.GhostActionButton
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.IconTileButton
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PauseIcon
import com.repcount.app.ui.components.PlayIcon
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.SettingsIcon
import com.repcount.app.ui.components.StatusPill
import com.repcount.app.ui.components.StopIcon
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.tracking.CameraPoseView
import com.repcount.app.ui.tracking.PoseSkeletonOverlay
import java.util.Locale

@Composable
fun ActiveTrackingScreen(
    config: WorkoutConfig,
    setIndex: Int,
    onSetComplete: (Int) -> Unit,
    onEndWorkout: (Int) -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }
    val counter = remember(setIndex, config.targetReps) { SquatRepCounter(targetReps = config.targetReps) }
    var pose by remember { mutableStateOf<BodyPose?>(null) }
    var metrics by remember { mutableStateOf(PoseMetrics(null, visible = false, confidence = 0f)) }
    var output by remember {
        mutableStateOf(
            RepCounterOutput(
                repCount = 0,
                phase = com.repcount.app.tracking.SquatPhase.WAITING_FOR_BODY,
                message = "Full body in frame",
                completedRep = false,
                averageKneeAngle = null,
                depthPercent = null,
            ),
        )
    }
    var repCount by remember(setIndex) { mutableIntStateOf(0) }
    var paused by remember(setIndex) { mutableStateOf(false) }
    var setFinished by remember(setIndex) { mutableStateOf(false) }
    var trackingError by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    LaunchedEffect(paused) {
        if (paused) counter.pause() else counter.resume()
    }
    DisposableEffect(tts) {
        tts.language = Locale.US
        onDispose { tts.shutdown() }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            CameraPoseView(
                modifier = Modifier.fillMaxSize(),
                onPose = { bodyPose ->
                    pose = bodyPose
                    val nextMetrics = bodyPose.toMetrics()
                    metrics = nextMetrics
                    val nextOutput = counter.process(nextMetrics)
                    output = nextOutput
                    repCount = nextOutput.repCount
                    if (nextOutput.completedRep) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (config.audioCues && ttsReady) {
                            tts.speak(nextOutput.repCount.toString(), TextToSpeech.QUEUE_FLUSH, null, "rep-${nextOutput.repCount}")
                        }
                    }
                    if (!setFinished && nextOutput.repCount >= config.targetReps) {
                        setFinished = true
                        onSetComplete(nextOutput.repCount)
                    }
                },
                onError = { trackingError = it.localizedMessage ?: "Pose tracker unavailable" },
            )
            PoseSkeletonOverlay(pose = pose, modifier = Modifier.fillMaxSize())
        } else {
            PermissionGate(onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) })
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.72f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.92f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(RepSpacing.Gutter),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                TrackingMetricPanel(
                    label = "Barbell Squat",
                    primary = repCount.toString(),
                    secondary = "Reps",
                    accent = true,
                )
                TrackingMetricPanel(
                    label = "Set",
                    primary = setIndex.toString(),
                    secondary = "/${config.targetSets}",
                    alignEnd = true,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                StatusPill(
                    text = if (paused) "Paused" else output.message,
                    danger = output.message == "Go lower",
                    accent = output.message == "Good rep" || output.message == "Set complete",
                )
                Spacer(Modifier.height(10.dp))
                trackingError?.let {
                    StatusPill(text = it, danger = true)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AngleStrip(metrics = metrics, paused = paused)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconTileButton(StopIcon, "End workout", danger = true, onClick = { onEndWorkout(repCount) })
                    IconTileButton(
                        icon = if (paused) PlayIcon else PauseIcon,
                        contentDescription = if (paused) "Resume" else "Pause",
                        modifier = Modifier.size(88.dp),
                        selected = true,
                        onClick = { paused = !paused },
                    )
                    IconTileButton(Icons.Outlined.Cameraswitch, "Front camera active", onClick = {
                        trackingError = "Front camera active"
                    })
                }
            }
        }
    }
}

@Composable
private fun TrackingMetricPanel(
    label: String,
    primary: String,
    secondary: String,
    accent: Boolean = false,
    alignEnd: Boolean = false,
) {
    HudPanel(
        modifier = Modifier
            .then(if (alignEnd) Modifier else Modifier),
        active = accent,
    ) {
        Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
            Label(label, accent = accent)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(primary, color = if (accent) RepColors.Volt else RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
                Text(secondary, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 10.dp))
            }
        }
    }
}

@Composable
private fun AngleStrip(metrics: PoseMetrics, paused: Boolean) {
    HudPanel(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Label("Depth Signal")
                Text(
                    metrics.depthLabel(),
                    color = RepColors.OnSurface,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Label(if (paused) "Mode" else "Confidence")
                Text(
                    if (paused) "PAUSED" else "${(metrics.confidence * 100).toInt()}%",
                    color = if (metrics.visible) RepColors.Volt else RepColors.OnVariant,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

private fun PoseMetrics.depthLabel(): String {
    val hipRatio = hipToKneeRatio
    val angle = averageKneeAngle
    return when {
        hipRatio != null && angle != null -> "${angle.toInt()}° knee - hip ${String.format(Locale.US, "%.2f", hipRatio)}"
        angle != null -> "${angle.toInt()}° knee angle"
        else -> "Waiting for landmarks"
    }
}

@Composable
private fun PermissionGate(onRequest: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        HudPanel(modifier = Modifier.padding(24.dp)) {
            Icon(CameraIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(12.dp))
            Text("Camera Access Required", color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
            Text(
                "RepCount uses the front camera for on-device pose tracking. Video is not saved.",
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(18.dp))
            PrimaryActionButton("Allow Camera", CameraIcon, Modifier.fillMaxWidth(), onRequest)
        }
    }
}
