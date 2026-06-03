package com.repcount.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.repcount.app.R
import com.repcount.app.data.tracking.PoseModelInitializationException
import com.repcount.app.data.tracking.PoseModelState
import com.repcount.app.domain.tracking.BodyPose
import com.repcount.app.domain.tracking.PoseMetrics
import com.repcount.app.domain.tracking.RepCounterOutput
import com.repcount.app.domain.tracking.RepPhase
import com.repcount.app.domain.tracking.TrackingCue
import com.repcount.app.domain.tracking.createExerciseRepCounter
import com.repcount.app.domain.workout.WorkoutConfig
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.logging.RecoverableAppEvent
import com.repcount.app.logging.RepCountLogger
import com.repcount.app.ui.tracking.NoTrackingCameraException
import com.repcount.app.ui.tracking.TrackingCameraLens
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun ActiveTrackingScreen(
    config: WorkoutConfig,
    setIndex: Int,
    onSetComplete: (Int) -> Unit,
    onEndWorkout: (Int) -> Unit,
    onCancelWorkout: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }
    val haptic = LocalHapticFeedback.current
    val three = stringResource(R.string.tracking_three)
    val two = stringResource(R.string.tracking_two)
    val one = stringResource(R.string.tracking_one)
    val go = stringResource(R.string.tracking_go)
    val holdStill = stringResource(R.string.tracking_hold_still)
    val stepBackIntoFrame = stringResource(R.string.tracking_step_back_into_frame)
    val keepHandsInFrame = stringResource(R.string.tracking_keep_hands_in_frame)
    val poseTrackerUnavailable = stringResource(R.string.tracking_pose_tracker_unavailable)
    val frontCameraActive = stringResource(R.string.tracking_front_camera_active)
    val backCameraFallback = stringResource(R.string.tracking_back_camera_fallback)
    val noCameraAvailable = stringResource(R.string.tracking_camera_unavailable)
    val cameraSetupFailed = stringResource(R.string.tracking_camera_setup_failed_body)
    val poseModelFailed = stringResource(R.string.tracking_pose_model_failed_body)
    val selectedExercise = remember(config.exerciseId) { WorkoutExercise.fromId(config.exerciseId) }
    if (selectedExercise == null || !selectedExercise.aiTrackingSupported) {
        InvalidTrackingConfig(onBack = onCancelWorkout)
        return
    }

    var cameraPermissionRequested by remember { mutableStateOf(false) }
    var cameraPermissionStatus by remember {
        mutableStateOf(
            resolveCameraPermissionStatus(
                hasPermission = context.hasCameraPermission(),
                hasRequestedPermission = false,
                shouldShowRationale = activity.shouldShowCameraRationale(),
            ),
        )
    }
    fun refreshCameraPermissionStatus(hasRequestedPermission: Boolean = cameraPermissionRequested) {
        cameraPermissionStatus = resolveCameraPermissionStatus(
            hasPermission = context.hasCameraPermission(),
            hasRequestedPermission = hasRequestedPermission,
            shouldShowRationale = activity.shouldShowCameraRationale(),
        )
    }
    fun openCameraPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        cameraPermissionRequested = true
        cameraPermissionStatus = resolveCameraPermissionStatus(
            hasPermission = granted,
            hasRequestedPermission = true,
            shouldShowRationale = activity.shouldShowCameraRationale(),
        )
    }
    fun requestCameraPermission() {
        cameraPermissionRequested = true
        permissionLauncher.launch(Manifest.permission.CAMERA)
    }
    val activeSetTargetReps = config.targetRepsForSet(setIndex)
    val counter = remember(setIndex, config.exerciseId, activeSetTargetReps) {
        createExerciseRepCounter(exerciseId = config.exerciseId, targetReps = activeSetTargetReps)
    }
    var pose by remember { mutableStateOf<BodyPose?>(null) }
    var metrics by remember { mutableStateOf(PoseMetrics(null, visible = false, confidence = 0f)) }
    var output by remember {
        mutableStateOf(
            RepCounterOutput(
                repCount = 0,
                phase = RepPhase.WAITING_FOR_BODY,
                cue = missingTrackingCue(selectedExercise),
                completedRep = false,
                averageKneeAngle = null,
                depthPercent = null,
            ),
        )
    }
    var repCount by remember(setIndex) { mutableIntStateOf(0) }
    var paused by remember(setIndex) { mutableStateOf(false) }
    var lifecyclePaused by remember(setIndex) { mutableStateOf(false) }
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
    var activeLens by remember { mutableStateOf<TrackingCameraLens?>(null) }
    var cameraNotice by remember { mutableStateOf<String?>(null) }
    var cameraFailure by remember { mutableStateOf<String?>(null) }
    var canRetryCamera by remember { mutableStateOf(true) }
    var cameraRetryToken by remember { mutableIntStateOf(0) }
    var poseModelState by remember { mutableStateOf(PoseModelState.Initializing) }
    var poseModelFailure by remember { mutableStateOf<String?>(null) }
    var trackingError by remember { mutableStateOf<String?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    val currentAudioCues by rememberUpdatedState(config.audioCues)
    val currentTtsReady by rememberUpdatedState(ttsReady)
    val tts = remember(context) {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }
    val trackingPaused = paused || lifecyclePaused

    LaunchedEffect(Unit) {
        if (cameraPermissionStatus == CameraPermissionStatus.Requestable && !cameraPermissionRequested) {
            requestCameraPermission()
        }
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> lifecyclePaused = false
                Lifecycle.Event.ON_RESUME -> {
                    lifecyclePaused = false
                    refreshCameraPermissionStatus()
                }
                Lifecycle.Event.ON_STOP -> {
                    lifecyclePaused = true
                    tts.stop()
                    val nextReadiness = readinessAfterLifecycleStop(readiness)
                    if (nextReadiness != readiness) {
                        readiness = nextReadiness
                        countdownSeconds = 3
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(trackingPaused) {
        if (trackingPaused) counter.pause() else counter.resume()
    }
    DisposableEffect(tts) {
        tts.language = Locale.US
        onDispose { tts.shutdown() }
    }
    LaunchedEffect(readiness, trackingPaused, setIndex) {
        if (readiness != TrackingReadiness.CountingDown || trackingPaused) return@LaunchedEffect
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
        output = output.copy(cue = TrackingCue.Ready)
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

    fun handlePose(bodyPose: BodyPose) {
        pose = bodyPose
        val nextMetrics = bodyPose.toMetrics()
        metrics = nextMetrics
        if (setFinished) return

        val nextMetricsVisible = nextMetrics.isVisibleForTracking(selectedExercise)
        if (trackingPaused) {
            output = counter.process(nextMetrics)
            return
        }

        if (!nextMetricsVisible) {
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
            val frameCue = if (countdownCompleted) {
                reacquireTrackingCue(selectedExercise)
            } else {
                missingTrackingCue(selectedExercise)
            }
            output = output.copy(cue = frameCue)
            val nowMillis = SystemClock.elapsedRealtime()
            if (
                currentAudioCues &&
                currentTtsReady &&
                nowMillis - lastFrameCueAtMillis >= FRAME_REACQUIRE_CUE_INTERVAL_MILLIS
            ) {
                lastFrameCueAtMillis = nowMillis
                val frameCueText = if (frameCue == TrackingCue.KeepHandsInFrame) {
                    keepHandsInFrame
                } else {
                    stepBackIntoFrame
                }
                tts.speak(frameCueText, TextToSpeech.QUEUE_FLUSH, null, "step-back-into-frame-$nowMillis")
            }
            return
        }

        if (readiness == TrackingReadiness.WaitingForBody) {
            if (countdownCompleted) {
                readiness = TrackingReadiness.Tracking
            } else {
                readiness = TrackingReadiness.CountingDown
                countdownSeconds = 3
                output = output.copy(cue = TrackingCue.Ready)
                return
            }
        }

        if (readiness == TrackingReadiness.CountingDown) {
            return
        }

        val nextOutput = counter.process(nextMetrics)
        output = nextOutput
        repCount = nextOutput.repCount
        if (nextOutput.completedRep) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val completedSet = nextOutput.repCount >= activeSetTargetReps
            if (!completedSet && currentAudioCues && currentTtsReady) {
                tts.speak(nextOutput.repCount.toString(), TextToSpeech.QUEUE_FLUSH, null, "rep-${nextOutput.repCount}")
            }
        }
        if (!setFinished && nextOutput.repCount >= activeSetTargetReps) {
            setFinished = true
            output = nextOutput.copy(
                cue = if (setIndex >= config.targetSets) TrackingCue.WorkoutCompleted else TrackingCue.SetComplete,
            )
            pendingSetCompletionReps = nextOutput.repCount
        }
    }

    val statusCue = resolveTrackingStatusCue(
        paused = trackingPaused,
        hasPendingSetCompletion = pendingSetCompletionReps != null,
        countdownCompleted = countdownCompleted,
        metricsVisible = metrics.isVisibleForTracking(selectedExercise),
        readiness = readiness,
        outputCue = output.cue,
        missingTrackingCue = missingTrackingCue(selectedExercise),
        reacquireTrackingCue = reacquireTrackingCue(selectedExercise),
    )
    val statusText = when {
        statusCue != null -> statusCue.label()
        readiness == TrackingReadiness.WaitingForBody -> holdStill
        readiness == TrackingReadiness.CountingDown -> countdownStatusText
        else -> output.cue.label()
    }
    val statusTone = trackingStatusTone(statusCue, isGoText = statusText == go)

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        ActiveTrackingCameraLayer(
            hasCameraPermission = cameraPermissionStatus == CameraPermissionStatus.Granted,
            pose = pose,
            onPose = ::handlePose,
            onError = { error ->
                RepCountLogger.recoverableFailure(RecoverableAppEvent.PoseProcessingFailed, error)
                if (error is PoseModelInitializationException) {
                    poseModelFailure = poseModelFailed
                    trackingError = null
                } else {
                    trackingError = if (error is NoTrackingCameraException) {
                        noCameraAvailable
                    } else {
                        error.localizedMessage ?: poseTrackerUnavailable
                    }
                }
            },
            onBindError = { error ->
                RepCountLogger.recoverableFailure(RecoverableAppEvent.CameraBindFailed, error)
                cameraFailure = if (error is NoTrackingCameraException) {
                    noCameraAvailable
                } else {
                    cameraSetupFailed
                }
                canRetryCamera = error !is NoTrackingCameraException
                trackingError = null
            },
            onLensChanged = { lens ->
                activeLens = lens
                cameraFailure = null
                canRetryCamera = true
                cameraNotice = if (lens == TrackingCameraLens.Back) backCameraFallback else null
            },
            onPoseModelStateChanged = { nextState ->
                poseModelState = nextState
                if (nextState != PoseModelState.Failed) {
                    poseModelFailure = null
                }
            },
            cameraFailure = cameraFailure,
            canRetryCamera = canRetryCamera,
            poseModelState = poseModelState,
            poseModelFailure = poseModelFailure,
            retryToken = cameraRetryToken,
            onRetryCamera = {
                cameraFailure = null
                trackingError = null
                poseModelFailure = null
                poseModelState = PoseModelState.Initializing
                cameraRetryToken += 1
            },
            onRetryPoseModel = {
                poseModelFailure = null
                poseModelState = PoseModelState.Initializing
                trackingError = null
                cameraRetryToken += 1
            },
            cameraPermissionStatus = cameraPermissionStatus,
            onRequestPermission = ::requestCameraPermission,
            onOpenPermissionSettings = ::openCameraPermissionSettings,
        )
        TrackingScrim()
        ActiveTrackingHud(
            selectedExercise = selectedExercise,
            repCount = repCount,
            targetReps = activeSetTargetReps,
            setIndex = setIndex,
            targetSets = config.targetSets,
            statusText = statusText,
            statusTone = statusTone,
            cameraNotice = cameraNotice,
            trackingError = trackingError,
            metrics = metrics,
            paused = trackingPaused,
            onEndWorkout = { onEndWorkout(repCount) },
            onTogglePaused = { paused = !paused },
            onCameraSwitch = {
                cameraNotice = when (activeLens) {
                    TrackingCameraLens.Back -> backCameraFallback
                    else -> frontCameraActive
                }
            },
        )
    }
}

private fun Context.hasCameraPermission(): Boolean {
    return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
}

private fun Activity?.shouldShowCameraRationale(): Boolean {
    return this?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA) } ?: false
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
