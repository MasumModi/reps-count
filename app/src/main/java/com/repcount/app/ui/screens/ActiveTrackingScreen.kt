package com.repcount.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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
import androidx.compose.runtime.rememberUpdatedState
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
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.tracking.BodyPose
import com.repcount.app.domain.tracking.PoseMetrics
import com.repcount.app.domain.tracking.RepCounterOutput
import com.repcount.app.domain.tracking.SquatPhase
import com.repcount.app.domain.tracking.SquatRepCounter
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

private const val USER_NOT_DETECTED_CUE_INTERVAL_MILLIS = 8_000L

private enum class TrackingReadiness {
    WaitingForBody,
    CountingDown,
    Tracking,
}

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
                phase = SquatPhase.WAITING_FOR_BODY,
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
    var pendingSetCompletionReps by remember(setIndex) { mutableStateOf<Int?>(null) }
    var readiness by remember(setIndex) { mutableStateOf(TrackingReadiness.WaitingForBody) }
    var countdownSeconds by remember(setIndex) { mutableIntStateOf(3) }
    var lastUserNotDetectedCueAtMillis by remember(setIndex) { mutableStateOf(0L) }
    var trackingError by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    val currentAudioCues by rememberUpdatedState(config.audioCues)
    val currentTtsReady by rememberUpdatedState(ttsReady)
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
    LaunchedEffect(readiness, paused, setIndex) {
        if (readiness != TrackingReadiness.CountingDown || paused) return@LaunchedEffect
        for ((number, word) in listOf(3 to "Three", 2 to "Two", 1 to "One")) {
            val stepStartedAtMillis = SystemClock.elapsedRealtime()
            countdownSeconds = number
            if (currentAudioCues && currentTtsReady) {
                tts.speakAndAwait(word, utteranceId = "countdown-$setIndex-$number")
            }
            val elapsedMillis = SystemClock.elapsedRealtime() - stepStartedAtMillis
            delay((1_000L - elapsedMillis).coerceAtLeast(0L))
        }
        countdownSeconds = 0
        if (currentAudioCues && currentTtsReady) {
            tts.speak("Go", TextToSpeech.QUEUE_FLUSH, null, "countdown-$setIndex-go")
        }
        counter.resetTrackingState()
        readiness = TrackingReadiness.Tracking
        output = output.copy(message = "Ready")
    }
    LaunchedEffect(pendingSetCompletionReps, setIndex, config.targetSets) {
        val completedReps = pendingSetCompletionReps ?: return@LaunchedEffect
        if (currentAudioCues && currentTtsReady) {
            tts.speakAndAwait(
                text = completionCue(completedReps, setIndex, config.targetSets),
                utteranceId = "completion-$setIndex-$completedReps",
            )
            delay(250L)
        } else {
            delay(650L)
        }
        onSetComplete(completedReps)
    }

    val statusText = when {
        paused -> "Paused"
        pendingSetCompletionReps != null -> output.message
        readiness == TrackingReadiness.WaitingForBody && !metrics.visible -> "Full body in frame"
        readiness == TrackingReadiness.WaitingForBody -> "Hold still"
        readiness == TrackingReadiness.CountingDown -> countdownMessage(countdownSeconds)
        else -> output.message
    }
    val statusDanger = statusText == "Go lower" || statusText == "Full body in frame"
    val statusAccent = statusText == "Good rep" ||
        statusText == "Set complete" ||
        statusText == "Workout completed" ||
        statusText == "Go"

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            CameraPoseView(
                modifier = Modifier.fillMaxSize(),
                onPose = { bodyPose ->
                    pose = bodyPose
                    val nextMetrics = bodyPose.toMetrics()
                    metrics = nextMetrics
                    if (setFinished) return@CameraPoseView

                    if (paused) {
                        output = counter.process(nextMetrics)
                        return@CameraPoseView
                    }

                    if (!nextMetrics.visible) {
                        if (readiness == TrackingReadiness.CountingDown) {
                            tts.stop()
                        }
                        if (readiness == TrackingReadiness.Tracking) {
                            val nextOutput = counter.process(nextMetrics)
                            output = nextOutput
                            repCount = nextOutput.repCount
                        } else {
                            counter.resetTrackingState()
                        }
                        readiness = TrackingReadiness.WaitingForBody
                        countdownSeconds = 3
                        output = output.copy(message = "Full body in frame")
                        val nowMillis = SystemClock.elapsedRealtime()
                        if (
                            currentAudioCues &&
                            currentTtsReady &&
                            nowMillis - lastUserNotDetectedCueAtMillis >= USER_NOT_DETECTED_CUE_INTERVAL_MILLIS
                        ) {
                            lastUserNotDetectedCueAtMillis = nowMillis
                            tts.speak("User not detected", TextToSpeech.QUEUE_FLUSH, null, "user-not-detected-$nowMillis")
                        }
                        return@CameraPoseView
                    }

                    if (readiness == TrackingReadiness.WaitingForBody) {
                        readiness = TrackingReadiness.CountingDown
                        countdownSeconds = 3
                        output = output.copy(message = "Starting in 3")
                        return@CameraPoseView
                    }

                    if (readiness == TrackingReadiness.CountingDown) {
                        output = output.copy(message = countdownMessage(countdownSeconds))
                        return@CameraPoseView
                    }

                    val nextOutput = counter.process(nextMetrics)
                    output = nextOutput
                    repCount = nextOutput.repCount
                    if (nextOutput.completedRep) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val completedSet = nextOutput.repCount >= config.targetReps
                        if (!completedSet && currentAudioCues && currentTtsReady) {
                            tts.speak(nextOutput.repCount.toString(), TextToSpeech.QUEUE_FLUSH, null, "rep-${nextOutput.repCount}")
                        }
                    }
                    if (!setFinished && nextOutput.repCount >= config.targetReps) {
                        setFinished = true
                        output = nextOutput.copy(
                            message = if (setIndex >= config.targetSets) "Workout completed" else "Set complete",
                        )
                        pendingSetCompletionReps = nextOutput.repCount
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
                    text = statusText,
                    danger = statusDanger,
                    accent = statusAccent,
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

private fun countdownMessage(seconds: Int): String {
    return if (seconds <= 0) "Go" else "Starting in $seconds"
}

private fun completionCue(reps: Int, setIndex: Int, targetSets: Int): String {
    return if (setIndex >= targetSets) {
        "$reps. Workout completed."
    } else {
        "$reps. Set complete."
    }
}

private suspend fun TextToSpeech.speakAndAwait(text: String, utteranceId: String): Boolean {
    return suspendCancellableCoroutine { continuation ->
        val completed = AtomicBoolean(false)

        fun finish(success: Boolean) {
            if (completed.compareAndSet(false, true)) {
                setOnUtteranceProgressListener(null)
                continuation.resume(success)
            }
        }

        setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(doneUtteranceId: String?) {
                    if (doneUtteranceId == utteranceId) finish(true)
                }

                @Deprecated("Deprecated in Android framework")
                override fun onError(errorUtteranceId: String?) {
                    if (errorUtteranceId == utteranceId) finish(false)
                }

                override fun onError(errorUtteranceId: String?, errorCode: Int) {
                    if (errorUtteranceId == utteranceId) finish(false)
                }
            },
        )

        val result = speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (result == TextToSpeech.ERROR) {
            finish(false)
        }

        continuation.invokeOnCancellation {
            if (completed.compareAndSet(false, true)) {
                setOnUtteranceProgressListener(null)
                stop()
            }
        }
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
            PrimaryActionButton("Allow Camera", CameraIcon, Modifier.fillMaxWidth(), onClick = onRequest)
        }
    }
}
