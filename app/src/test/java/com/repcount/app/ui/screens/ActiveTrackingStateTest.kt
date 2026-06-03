package com.repcount.app.ui.screens

import com.repcount.app.domain.tracking.PoseMetrics
import com.repcount.app.domain.tracking.TrackingCue
import com.repcount.app.domain.workout.WorkoutExercise
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActiveTrackingStateTest {
    @Test
    fun pausedStatusOverridesCounterCue() {
        val cue = resolveTrackingStatusCue(
            paused = true,
            hasPendingSetCompletion = false,
            countdownCompleted = false,
            metricsVisible = true,
            readiness = TrackingReadiness.Tracking,
            outputCue = TrackingCue.GoodRep,
        )

        assertEquals(TrackingCue.Paused, cue)
    }

    @Test
    fun waitingForBodyWithoutVisibleMetricsShowsFrameCue() {
        val cue = resolveTrackingStatusCue(
            paused = false,
            hasPendingSetCompletion = false,
            countdownCompleted = false,
            metricsVisible = false,
            readiness = TrackingReadiness.WaitingForBody,
            outputCue = TrackingCue.Ready,
        )

        assertEquals(TrackingCue.FullBodyInFrame, cue)
    }

    @Test
    fun waitingForBicepCurlHandsShowsHandFrameCue() {
        val cue = resolveTrackingStatusCue(
            paused = false,
            hasPendingSetCompletion = false,
            countdownCompleted = false,
            metricsVisible = false,
            readiness = TrackingReadiness.WaitingForBody,
            outputCue = TrackingCue.Ready,
            missingTrackingCue = TrackingCue.KeepHandsInFrame,
        )

        assertEquals(TrackingCue.KeepHandsInFrame, cue)
    }

    @Test
    fun bicepCurlVisibilityUsesArmLandmarks() {
        val upperBodyMetrics = PoseMetrics(
            averageKneeAngle = null,
            visible = false,
            confidence = 0.9f,
            leftElbowAngle = 160f,
            leftWristAboveElbowRatio = -0.8f,
        )
        val missingArmMetrics = PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
        )

        assertTrue(upperBodyMetrics.isVisibleForTracking(WorkoutExercise.BicepCurls))
        assertFalse(missingArmMetrics.isVisibleForTracking(WorkoutExercise.BicepCurls))
        assertFalse(upperBodyMetrics.isVisibleForTracking(WorkoutExercise.Squats))
    }

    @Test
    fun countingDownUsesCountdownTextInsteadOfCue() {
        val cue = resolveTrackingStatusCue(
            paused = false,
            hasPendingSetCompletion = false,
            countdownCompleted = false,
            metricsVisible = true,
            readiness = TrackingReadiness.CountingDown,
            outputCue = TrackingCue.Ready,
        )

        assertNull(cue)
    }

    @Test
    fun statusToneMapsFormWarningsAndSuccesses() {
        assertEquals(TrackingStatusTone.Danger, trackingStatusTone(TrackingCue.GoLower, isGoText = false))
        assertEquals(TrackingStatusTone.Accent, trackingStatusTone(TrackingCue.GoodRep, isGoText = false))
        assertEquals(TrackingStatusTone.Accent, trackingStatusTone(null, isGoText = true))
        assertEquals(TrackingStatusTone.Default, trackingStatusTone(TrackingCue.Ready, isGoText = false))
    }

    @Test
    fun countdownMessageUsesGoAtZero() {
        assertEquals("Starting in 2", countdownMessage(seconds = 2, go = "Go", startingIn = "Starting in 2"))
        assertEquals("Go", countdownMessage(seconds = 0, go = "Go", startingIn = "Starting in 0"))
    }

    @Test
    fun cameraPermissionStatusDistinguishesDeniedAndPermanentlyDenied() {
        assertEquals(
            CameraPermissionStatus.Granted,
            resolveCameraPermissionStatus(
                hasPermission = true,
                hasRequestedPermission = false,
                shouldShowRationale = false,
            ),
        )
        assertEquals(
            CameraPermissionStatus.Requestable,
            resolveCameraPermissionStatus(
                hasPermission = false,
                hasRequestedPermission = false,
                shouldShowRationale = false,
            ),
        )
        assertEquals(
            CameraPermissionStatus.Denied,
            resolveCameraPermissionStatus(
                hasPermission = false,
                hasRequestedPermission = true,
                shouldShowRationale = true,
            ),
        )
        assertEquals(
            CameraPermissionStatus.PermanentlyDenied,
            resolveCameraPermissionStatus(
                hasPermission = false,
                hasRequestedPermission = true,
                shouldShowRationale = false,
            ),
        )
    }

    @Test
    fun lifecycleStopResetsOnlyActiveCountdown() {
        assertEquals(
            TrackingReadiness.WaitingForBody,
            readinessAfterLifecycleStop(TrackingReadiness.CountingDown),
        )
        assertEquals(
            TrackingReadiness.Tracking,
            readinessAfterLifecycleStop(TrackingReadiness.Tracking),
        )
    }
}
