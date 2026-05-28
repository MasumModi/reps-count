package com.repcount.app.ui.screens

import com.repcount.app.ui.design.RepDimens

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
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import com.repcount.app.R
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.domain.tracking.BodyPose
import com.repcount.app.domain.tracking.PoseMetrics
import com.repcount.app.domain.tracking.RepCounterOutput
import com.repcount.app.domain.tracking.RepPhase
import com.repcount.app.domain.tracking.createExerciseRepCounter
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

private const val FRAME_REACQUIRE_CUE_INTERVAL_MILLIS = 8_000L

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
    val fullBodyInFrame = stringResource(R.string.tracking_full_body_in_frame)
    val three = stringResource(R.string.tracking_three)
    val two = stringResource(R.string.tracking_two)
    val one = stringResource(R.string.tracking_one)
    val go = stringResource(R.string.tracking_go)
    val ready = stringResource(R.string.tracking_ready)
    val pausedText = stringResource(R.string.tracking_paused)
    val holdStill = stringResource(R.string.tracking_hold_still)
    val goLower = stringResource(R.string.tracking_go_lower)
    val keepBodyStraight = stringResource(R.string.tracking_keep_body_straight)
    val goodRep = stringResource(R.string.tracking_good_rep)
    val setComplete = stringResource(R.string.tracking_set_complete)
    val workoutCompleted = stringResource(R.string.tracking_workout_completed)
    val stepBackIntoFrame = stringResource(R.string.tracking_step_back_into_frame)
    val poseTrackerUnavailable = stringResource(R.string.tracking_pose_tracker_unavailable)
    val frontCameraActive = stringResource(R.string.cd_front_camera_active)
    val startingIn3 = stringResource(R.string.tracking_starting_in, 3)
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasCameraPermission = granted
    }
    val selectedExercise = remember(config.exercise) { WorkoutExercise.fromDisplayName(config.exercise) }
    val counter = remember(setIndex, config.exercise, config.targetReps) {
        createExerciseRepCounter(exercise = config.exercise, targetReps = config.targetReps)
    }
    var pose by remember { mutableStateOf<BodyPose?>(null) }
    var metrics by remember { mutableStateOf(PoseMetrics(null, visible = false, confidence = 0f)) }
    var output by remember {
        mutableStateOf(
            RepCounterOutput(
                repCount = 0,
                phase = RepPhase.WAITING_FOR_BODY,
                message = fullBodyInFrame,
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
    val completionCue = if (setIndex >= config.targetSets) {
        stringResource(R.string.tracking_completed_spoken, pendingSetCompletionReps ?: 0)
    } else {
        stringResource(R.string.tracking_set_complete_spoken, pendingSetCompletionReps ?: 0)
    }
    var readiness by remember(setIndex) { mutableStateOf(TrackingReadiness.WaitingForBody) }
    var countdownSeconds by remember(setIndex) { mutableIntStateOf(3) }
    val countdownStatusText = countdownMessage(
        seconds = countdownSeconds,
        go = go,
        startingIn = stringResource(R.string.tracking_starting_in, countdownSeconds),
    )
    var countdownCompleted by remember(setIndex) { mutableStateOf(false) }
    var lastFrameCueAtMillis by remember(setIndex) { mutableLongStateOf(0L) }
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
        for ((number, word) in listOf(3 to three, 2 to two, 1 to one)) {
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
            tts.speak(go, TextToSpeech.QUEUE_FLUSH, null, "countdown-$setIndex-go")
        }
        counter.resetTrackingState()
        countdownCompleted = true
        readiness = TrackingReadiness.Tracking
        output = output.copy(message = ready)
    }
    LaunchedEffect(pendingSetCompletionReps, setIndex, config.targetSets) {
        val completedReps = pendingSetCompletionReps ?: return@LaunchedEffect
        if (currentAudioCues && currentTtsReady) {
            tts.speakAndAwait(
                text = completionCue,
                utteranceId = "completion-$setIndex-$completedReps",
            )
            delay(250L)
        } else {
            delay(650L)
        }
        onSetComplete(completedReps)
    }

    val statusText = when {
        paused -> pausedText
        pendingSetCompletionReps != null -> output.message
        countdownCompleted && !metrics.visible -> stepBackIntoFrame
        readiness == TrackingReadiness.WaitingForBody && !metrics.visible -> fullBodyInFrame
        readiness == TrackingReadiness.WaitingForBody -> holdStill
        readiness == TrackingReadiness.CountingDown -> countdownStatusText
        else -> output.message
    }
    val statusDanger = statusText == goLower ||
        statusText == keepBodyStraight ||
        statusText == stepBackIntoFrame ||
        statusText == fullBodyInFrame
    val statusAccent = statusText == goodRep ||
        statusText == setComplete ||
        statusText == workoutCompleted ||
        statusText == go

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
                        if (readiness == TrackingReadiness.Tracking || countdownCompleted) {
                            val nextOutput = counter.process(nextMetrics)
                            output = nextOutput
                            repCount = nextOutput.repCount
                            readiness = TrackingReadiness.Tracking
                        } else {
                            counter.resetTrackingState()
                            readiness = TrackingReadiness.WaitingForBody
                            countdownSeconds = 3
                        }
                        output = output.copy(message = if (countdownCompleted) stepBackIntoFrame else fullBodyInFrame)
                        val nowMillis = SystemClock.elapsedRealtime()
                        if (
                            currentAudioCues &&
                            currentTtsReady &&
                            nowMillis - lastFrameCueAtMillis >= FRAME_REACQUIRE_CUE_INTERVAL_MILLIS
                        ) {
                            lastFrameCueAtMillis = nowMillis
                            tts.speak(stepBackIntoFrame, TextToSpeech.QUEUE_FLUSH, null, "step-back-into-frame-$nowMillis")
                        }
                        return@CameraPoseView
                    }

                    if (readiness == TrackingReadiness.WaitingForBody) {
                        if (countdownCompleted) {
                            readiness = TrackingReadiness.Tracking
                        } else {
                            readiness = TrackingReadiness.CountingDown
                            countdownSeconds = 3
                            output = output.copy(message = startingIn3)
                            return@CameraPoseView
                        }
                    }

                    if (readiness == TrackingReadiness.CountingDown) {
                        output = output.copy(
                            message = countdownStatusText,
                        )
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
                            message = if (setIndex >= config.targetSets) workoutCompleted else setComplete,
                        )
                        pendingSetCompletionReps = nextOutput.repCount
                    }
                },
                onError = { trackingError = it.localizedMessage ?: poseTrackerUnavailable },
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
                    label = selectedExercise.displayName,
                    primary = repCount.toString(),
                    secondary = stringResource(R.string.label_reps),
                    accent = true,
                )
                TrackingMetricPanel(
                    label = stringResource(R.string.tracking_set),
                    primary = setIndex.toString(),
                    secondary = stringResource(R.string.tracking_target_sets, config.targetSets),
                    alignEnd = true,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                StatusPill(
                    text = statusText,
                    danger = statusDanger,
                    accent = statusAccent,
                )
                Spacer(Modifier.height(RepDimens.Dp10))
                trackingError?.let {
                    StatusPill(text = it, danger = true)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
                AngleStrip(metrics = metrics, paused = paused, exercise = selectedExercise)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconTileButton(StopIcon, stringResource(R.string.cd_end_workout), danger = true, onClick = { onEndWorkout(repCount) })
                    IconTileButton(
                        icon = if (paused) PlayIcon else PauseIcon,
                        contentDescription = if (paused) stringResource(R.string.cd_resume) else stringResource(R.string.cd_pause),
                        modifier = Modifier.size(RepDimens.Dp88),
                        selected = true,
                        onClick = { paused = !paused },
                    )
                    IconTileButton(Icons.Outlined.Cameraswitch, frontCameraActive, onClick = {
                        trackingError = frontCameraActive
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
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
                Text(primary, color = if (accent) RepColors.Volt else RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
                Text(secondary, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = RepDimens.Dp10))
            }
        }
    }
}

@Composable
private fun AngleStrip(metrics: PoseMetrics, paused: Boolean, exercise: WorkoutExercise) {
    HudPanel(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Label(stringResource(R.string.tracking_depth_signal))
                Text(
                    metrics.depthLabel(exercise),
                    color = RepColors.OnSurface,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Label(if (paused) stringResource(R.string.tracking_mode) else stringResource(R.string.tracking_confidence))
                Text(
                    if (paused) stringResource(R.string.tracking_paused_caps) else stringResource(R.string.profile_percent, (metrics.confidence * 100).toInt()),
                    color = if (metrics.visible) RepColors.Volt else RepColors.OnVariant,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun PoseMetrics.depthLabel(exercise: WorkoutExercise): String {
    return when (exercise) {
        WorkoutExercise.PushUps -> {
            val elbowAngle = averageElbowAngle
            val bodyLine = bodyLineDeviationRatio
            when {
                elbowAngle != null && bodyLine != null -> stringResource(
                    R.string.tracking_elbow_line,
                    elbowAngle.toInt(),
                    (bodyLine * 100f).toInt().coerceAtLeast(0),
                )
                elbowAngle != null -> stringResource(R.string.tracking_elbow_angle, elbowAngle.toInt())
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.TricepsDips -> {
            val elbowAngle = averageElbowAngle
            when {
                elbowAngle != null -> stringResource(R.string.tracking_elbow_angle, elbowAngle.toInt())
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.SitUps -> {
            val torsoRisePercent = torsoRisePercent()
            when {
                torsoRisePercent != null -> stringResource(R.string.tracking_torso_rise, torsoRisePercent)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.ShoulderTaps -> {
            val tapSignal = shoulderTapSignalPercent()
            when {
                tapSignal != null -> stringResource(R.string.tracking_tap_signal, tapSignal)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.SupermanRaises -> {
            val extensionSignal = supermanExtensionPercent()
            when {
                extensionSignal != null -> stringResource(R.string.tracking_extension_signal, extensionSignal)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.Squats -> {
            val hipRatio = hipToKneeRatio
            val angle = averageKneeAngle
            when {
                hipRatio != null && angle != null -> stringResource(R.string.tracking_knee_hip, angle.toInt(), String.format(Locale.US, "%.2f", hipRatio))
                angle != null -> stringResource(R.string.tracking_knee_angle, angle.toInt())
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        else -> stringResource(R.string.tracking_waiting_for_landmarks)
    }
}

private fun PoseMetrics.torsoRisePercent(): Int? {
    val shoulderY = shoulderCenterY ?: return null
    val hipY = hipCenterY ?: return null
    val height = bodyHeight ?: return null
    return (((hipY - shoulderY) / height.coerceAtLeast(1f)) * 100f).toInt().coerceAtLeast(0)
}

private fun PoseMetrics.shoulderTapSignalPercent(): Int? {
    val leftDistance = leftWristToRightShoulderRatio ?: return null
    val rightDistance = rightWristToLeftShoulderRatio ?: return null
    val closestDistance = minOf(leftDistance, rightDistance)
    val signal = (0.72f - closestDistance) / (0.72f - 0.42f)
    return (signal * 100f).toInt().coerceIn(0, 100)
}

private fun PoseMetrics.supermanExtensionPercent(): Int? {
    val shoulderY = shoulderCenterY ?: return null
    val hipY = hipCenterY ?: return null
    val ankleY = ankleCenterY ?: return null
    val length = bodyLength ?: return null
    val shoulderLift = ((hipY - shoulderY) / length.coerceAtLeast(1f)).coerceAtLeast(0f)
    val ankleLift = ((hipY - ankleY) / length.coerceAtLeast(1f)).coerceAtLeast(0f)
    val shoulderScore = shoulderLift / 0.09f
    val ankleScore = ankleLift / 0.045f
    return (minOf(shoulderScore, ankleScore) * 100f).toInt().coerceIn(0, 100)
}

private fun countdownMessage(seconds: Int, go: String, startingIn: String): String {
    return if (seconds <= 0) go else startingIn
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
        HudPanel(modifier = Modifier.padding(RepDimens.Dp24)) {
            Icon(CameraIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp34))
            Spacer(Modifier.height(RepDimens.Dp12))
            Text(stringResource(R.string.tracking_camera_required), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.tracking_camera_required_body),
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(RepDimens.Dp18))
            PrimaryActionButton(stringResource(R.string.action_allow_camera), CameraIcon, Modifier.fillMaxWidth(), onClick = onRequest)
        }
    }
}
