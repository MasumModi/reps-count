package com.repcount.app.ui.screens

import com.repcount.app.domain.tracking.TrackingCue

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
): TrackingCue? {
    return when {
        paused -> TrackingCue.Paused
        hasPendingSetCompletion -> outputCue
        countdownCompleted && !metricsVisible -> TrackingCue.StepBackIntoFrame
        readiness == TrackingReadiness.WaitingForBody && !metricsVisible -> TrackingCue.FullBodyInFrame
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

internal fun readinessAfterLifecycleStop(readiness: TrackingReadiness): TrackingReadiness {
    return if (readiness == TrackingReadiness.CountingDown) {
        TrackingReadiness.WaitingForBody
    } else {
        readiness
    }
}
