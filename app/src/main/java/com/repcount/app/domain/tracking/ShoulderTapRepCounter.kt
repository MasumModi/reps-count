package com.repcount.app.domain.tracking

class ShoulderTapRepCounter(
    private val targetReps: Int,
    private val tapThresholdRatio: Float = 0.42f,
    private val releaseThresholdRatio: Float = 0.72f,
    private val debounceMillis: Long = 350L,
    private val maxBodyLineDeviationRatio: Float = 0.22f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedPlank: Boolean = false
    private var activeTapSide: TapSide? = null
    private var lastCountedSide: TapSide? = null

    override fun pause() {
        paused = true
    }

    override fun resume() {
        paused = false
        if (phase == RepPhase.PAUSED) {
            phase = RepPhase.WAITING_FOR_BODY
        }
    }

    override fun reset() {
        reps = 0
        lastRepAtMillis = Long.MIN_VALUE
        paused = false
        resetTrackingState()
    }

    override fun resetTrackingState() {
        phase = RepPhase.WAITING_FOR_BODY
        calibratedPlank = false
        activeTapSide = null
        lastCountedSide = null
    }

    fun process(pose: BodyPose, timestampMillis: Long = System.currentTimeMillis()): RepCounterOutput {
        return process(pose.toMetrics(), timestampMillis)
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, depthPercent = metrics.tapSignalPercent())
        }

        if (!metrics.visible || !metrics.hasTapLandmarks()) {
            resetTrackingState()
            return output(TrackingCue.FullBodyInFrame, completedRep = false, depthPercent = null)
        }

        if (!bodyAligned(metrics)) {
            activeTapSide = null
            phase = RepPhase.DESCENDING
            return output(TrackingCue.KeepBodyStraight, completedRep = false, depthPercent = metrics.tapSignalPercent())
        }

        val currentTap = currentTap(metrics)
        if (!calibratedPlank) {
            return if (currentTap == null && handsReleased(metrics)) {
                calibratedPlank = true
                phase = RepPhase.STANDING
                output(TrackingCue.Ready, completedRep = false, depthPercent = metrics.tapSignalPercent())
            } else {
                phase = RepPhase.WAITING_FOR_BODY
                output(TrackingCue.StartInPlank, completedRep = false, depthPercent = metrics.tapSignalPercent())
            }
        }

        if (currentTap == null) {
            if (handsReleased(metrics)) {
                activeTapSide = null
            }
            phase = RepPhase.STANDING
            return output(TrackingCue.TapShoulder, completedRep = false, depthPercent = metrics.tapSignalPercent())
        }

        if (activeTapSide == currentTap) {
            phase = RepPhase.BOTTOM
            return output(TrackingCue.TapShoulder, completedRep = false, depthPercent = metrics.tapSignalPercent())
        }

        activeTapSide = currentTap
        phase = RepPhase.BOTTOM

        if (currentTap == lastCountedSide) {
            return output(TrackingCue.AlternateSides, completedRep = false, depthPercent = metrics.tapSignalPercent())
        }

        if (!canCount(timestampMillis)) {
            return output(TrackingCue.TapShoulder, completedRep = false, depthPercent = metrics.tapSignalPercent())
        }

        reps += 1
        lastRepAtMillis = timestampMillis
        lastCountedSide = currentTap
        return output(
            cue = if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep,
            completedRep = true,
            depthPercent = metrics.tapSignalPercent(),
        )
    }

    private fun canCount(timestampMillis: Long): Boolean {
        return lastRepAtMillis == Long.MIN_VALUE || timestampMillis - lastRepAtMillis >= debounceMillis
    }

    private fun bodyAligned(metrics: PoseMetrics): Boolean {
        val deviation = metrics.bodyLineDeviationRatio ?: return true
        return deviation <= maxBodyLineDeviationRatio
    }

    private fun currentTap(metrics: PoseMetrics): TapSide? {
        val leftDistance = metrics.leftWristToRightShoulderRatio ?: return null
        val rightDistance = metrics.rightWristToLeftShoulderRatio ?: return null
        val leftTapped = leftDistance <= tapThresholdRatio
        val rightTapped = rightDistance <= tapThresholdRatio
        return when {
            leftTapped && rightTapped -> if (leftDistance <= rightDistance) TapSide.LeftHand else TapSide.RightHand
            leftTapped -> TapSide.LeftHand
            rightTapped -> TapSide.RightHand
            else -> null
        }
    }

    private fun handsReleased(metrics: PoseMetrics): Boolean {
        val leftDistance = metrics.leftWristToRightShoulderRatio ?: return false
        val rightDistance = metrics.rightWristToLeftShoulderRatio ?: return false
        return leftDistance >= releaseThresholdRatio && rightDistance >= releaseThresholdRatio
    }

    private fun PoseMetrics.hasTapLandmarks(): Boolean {
        return leftWristToRightShoulderRatio != null && rightWristToLeftShoulderRatio != null
    }

    private fun PoseMetrics.tapSignalPercent(): Int? {
        val leftDistance = leftWristToRightShoulderRatio ?: return null
        val rightDistance = rightWristToLeftShoulderRatio ?: return null
        val closestDistance = minOf(leftDistance, rightDistance)
        val signal = (releaseThresholdRatio - closestDistance) / (releaseThresholdRatio - tapThresholdRatio)
        return (signal * 100f).toInt().coerceIn(0, 100)
    }

    private fun output(cue: TrackingCue, completedRep: Boolean, depthPercent: Int?): RepCounterOutput {
        return RepCounterOutput(
            repCount = reps,
            phase = phase,
            cue = cue,
            completedRep = completedRep,
            averageKneeAngle = null,
            depthPercent = depthPercent,
        )
    }

    private enum class TapSide {
        LeftHand,
        RightHand,
    }
}
