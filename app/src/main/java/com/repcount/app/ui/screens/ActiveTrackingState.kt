package com.repcount.app.ui.screens

import com.repcount.app.domain.tracking.PoseMetrics
import com.repcount.app.domain.tracking.TrackingCue
import com.repcount.app.domain.workout.WorkoutExercise

internal enum class TrackingReadiness {
    WaitingForBody,
    CountingDown,
    Tracking,
}

internal enum class TrackingStatusTone {
    Default,
    Danger,
    Accent,
}

internal enum class CameraPermissionStatus {
    Granted,
    Requestable,
    Denied,
    PermanentlyDenied,
}

internal fun resolveCameraPermissionStatus(
    hasPermission: Boolean,
    hasRequestedPermission: Boolean,
    shouldShowRationale: Boolean,
): CameraPermissionStatus {
    return when {
        hasPermission -> CameraPermissionStatus.Granted
        !hasRequestedPermission -> CameraPermissionStatus.Requestable
        shouldShowRationale -> CameraPermissionStatus.Denied
        else -> CameraPermissionStatus.PermanentlyDenied
    }
}

internal fun resolveTrackingStatusCue(
    paused: Boolean,
    hasPendingSetCompletion: Boolean,
    countdownCompleted: Boolean,
    metricsVisible: Boolean,
    readiness: TrackingReadiness,
    outputCue: TrackingCue,
    missingTrackingCue: TrackingCue = TrackingCue.FullBodyInFrame,
    reacquireTrackingCue: TrackingCue = TrackingCue.StepBackIntoFrame,
): TrackingCue? {
    return when {
        paused -> TrackingCue.Paused
        hasPendingSetCompletion -> outputCue
        countdownCompleted && !metricsVisible -> reacquireTrackingCue
        readiness == TrackingReadiness.WaitingForBody && !metricsVisible -> missingTrackingCue
        readiness == TrackingReadiness.WaitingForBody -> null
        readiness == TrackingReadiness.CountingDown -> null
        else -> outputCue
    }
}

internal fun trackingStatusTone(cue: TrackingCue?, isGoText: Boolean): TrackingStatusTone {
    return when (cue) {
        TrackingCue.GoLower,
        TrackingCue.KeepBodyStraight,
        TrackingCue.StepBackIntoFrame,
        TrackingCue.KeepHandsInFrame,
        TrackingCue.FullBodyInFrame -> TrackingStatusTone.Danger
        TrackingCue.GoodRep,
        TrackingCue.SetComplete,
        TrackingCue.WorkoutCompleted -> TrackingStatusTone.Accent
        else -> if (isGoText) TrackingStatusTone.Accent else TrackingStatusTone.Default
    }
}

internal fun countdownMessage(seconds: Int, go: String, startingIn: String): String {
    return if (seconds <= 0) go else startingIn
}

internal fun PoseMetrics.isVisibleForTracking(exercise: WorkoutExercise): Boolean {
    return when (exercise) {
        WorkoutExercise.BicepCurls -> hasBicepCurlArmLandmarks()
        else -> visible
    }
}

internal fun missingTrackingCue(exercise: WorkoutExercise): TrackingCue {
    return when (exercise) {
        WorkoutExercise.BicepCurls -> TrackingCue.KeepHandsInFrame
        else -> TrackingCue.FullBodyInFrame
    }
}

internal fun reacquireTrackingCue(exercise: WorkoutExercise): TrackingCue {
    return when (exercise) {
        WorkoutExercise.BicepCurls -> TrackingCue.KeepHandsInFrame
        else -> TrackingCue.StepBackIntoFrame
    }
}

internal fun readinessAfterLifecycleStop(readiness: TrackingReadiness): TrackingReadiness {
    return if (readiness == TrackingReadiness.CountingDown) {
        TrackingReadiness.WaitingForBody
    } else {
        readiness
    }
}

private fun PoseMetrics.hasBicepCurlArmLandmarks(): Boolean {
    return (leftElbowAngle != null && leftWristAboveElbowRatio != null) ||
        (rightElbowAngle != null && rightWristAboveElbowRatio != null)
}
