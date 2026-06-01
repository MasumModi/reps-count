package com.repcount.app.domain.tracking

class MountainClimberRepCounter(
    private val targetReps: Int,
    private val driveThresholdRatio: Float = 0.42f,
    private val releaseThresholdRatio: Float = 0.68f,
    private val debounceMillis: Long = 300L,
    private val maxBodyLineDeviationRatio: Float = 0.30f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedPlank: Boolean = false
    private var activeDriveSide: DriveSide? = null
    private var lastCountedSide: DriveSide? = null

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
        activeDriveSide = null
        lastCountedSide = null
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, depthPercent = metrics.kneeDriveSignalPercent())
        }

        if (!metrics.visible || !metrics.hasKneeDriveLandmarks()) {
            resetTrackingState()
            return output(TrackingCue.FullBodyInFrame, completedRep = false, depthPercent = null)
        }

        if (!bodyAligned(metrics)) {
            activeDriveSide = null
            phase = RepPhase.DESCENDING
            return output(TrackingCue.KeepBodyStraight, completedRep = false, depthPercent = metrics.kneeDriveSignalPercent())
        }

        val currentDrive = currentDrive(metrics)
        if (!calibratedPlank) {
            return if (currentDrive == null && legsReleased(metrics)) {
                calibratedPlank = true
                phase = RepPhase.STANDING
                output(TrackingCue.Ready, completedRep = false, depthPercent = metrics.kneeDriveSignalPercent())
            } else {
                phase = RepPhase.WAITING_FOR_BODY
                output(TrackingCue.StartInPlank, completedRep = false, depthPercent = metrics.kneeDriveSignalPercent())
            }
        }

        if (currentDrive == null) {
            if (legsReleased(metrics)) {
                activeDriveSide = null
            }
            phase = RepPhase.STANDING
            return output(TrackingCue.DriveKnee, completedRep = false, depthPercent = metrics.kneeDriveSignalPercent())
        }

        if (activeDriveSide == currentDrive) {
            phase = RepPhase.BOTTOM
            return output(TrackingCue.DriveKnee, completedRep = false, depthPercent = metrics.kneeDriveSignalPercent())
        }

        activeDriveSide = currentDrive
        phase = RepPhase.BOTTOM

        if (currentDrive == lastCountedSide) {
            return output(TrackingCue.AlternateSides, completedRep = false, depthPercent = metrics.kneeDriveSignalPercent())
        }

        if (!canCount(timestampMillis)) {
            return output(TrackingCue.DriveKnee, completedRep = false, depthPercent = metrics.kneeDriveSignalPercent())
        }

        reps += 1
        lastRepAtMillis = timestampMillis
        lastCountedSide = currentDrive
        return output(
            cue = if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep,
            completedRep = true,
            depthPercent = metrics.kneeDriveSignalPercent(),
        )
    }

    private fun canCount(timestampMillis: Long): Boolean {
        return lastRepAtMillis == Long.MIN_VALUE || timestampMillis - lastRepAtMillis >= debounceMillis
    }

    private fun bodyAligned(metrics: PoseMetrics): Boolean {
        val deviation = metrics.bodyLineDeviationRatio ?: return true
        return deviation <= maxBodyLineDeviationRatio
    }

    private fun currentDrive(metrics: PoseMetrics): DriveSide? {
        val leftDistance = metrics.leftKneeToShoulderRatio ?: return null
        val rightDistance = metrics.rightKneeToShoulderRatio ?: return null
        val leftDriven = leftDistance <= driveThresholdRatio
        val rightDriven = rightDistance <= driveThresholdRatio
        return when {
            leftDriven && rightDriven -> if (leftDistance <= rightDistance) DriveSide.LeftKnee else DriveSide.RightKnee
            leftDriven -> DriveSide.LeftKnee
            rightDriven -> DriveSide.RightKnee
            else -> null
        }
    }

    private fun legsReleased(metrics: PoseMetrics): Boolean {
        val leftDistance = metrics.leftKneeToShoulderRatio ?: return false
        val rightDistance = metrics.rightKneeToShoulderRatio ?: return false
        return leftDistance >= releaseThresholdRatio && rightDistance >= releaseThresholdRatio
    }

    private fun PoseMetrics.hasKneeDriveLandmarks(): Boolean {
        return leftKneeToShoulderRatio != null && rightKneeToShoulderRatio != null
    }

    private fun PoseMetrics.kneeDriveSignalPercent(): Int? {
        val leftDistance = leftKneeToShoulderRatio ?: return null
        val rightDistance = rightKneeToShoulderRatio ?: return null
        val closestDistance = minOf(leftDistance, rightDistance)
        val signal = (releaseThresholdRatio - closestDistance) / (releaseThresholdRatio - driveThresholdRatio)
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

    private enum class DriveSide {
        LeftKnee,
        RightKnee,
    }
}
