package com.repcount.app.domain.tracking

class PlankUpDownRepCounter(
    private val targetReps: Int,
    private val highPlankThreshold: Float = 155f,
    private val forearmThreshold: Float = 105f,
    private val debounceMillis: Long = 550L,
    private val smoothing: Float = 0.35f,
    private val maxBodyLineDeviationRatio: Float = 0.24f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedHighPlank: Boolean = false
    private var reachedForearms: Boolean = false
    private var smoothedAngle: Float? = null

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
        calibratedHighPlank = false
        reachedForearms = false
        smoothedAngle = null
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, angle = metrics.averageElbowAngle, depthPercent = metrics.depthPercent())
        }

        val rawAngle = metrics.averageElbowAngle
        if (!metrics.visible || rawAngle == null) {
            resetTrackingState()
            return output(TrackingCue.FullBodyInFrame, completedRep = false, angle = null, depthPercent = null)
        }

        val angle = rawAngle
        val reportedAngle = smooth(rawAngle)
        val depthScore = depthScore(angle)
        val depthPercent = (depthScore * 100f).toInt().coerceIn(0, 100)
        val bodyAligned = bodyAligned(metrics)
        val highPlank = angle >= highPlankThreshold
        val forearms = angle <= forearmThreshold || depthScore >= 0.92f

        var completedRep = false
        val cue = when {
            !bodyAligned -> {
                phase = if (phase == RepPhase.BOTTOM) RepPhase.BOTTOM else RepPhase.DESCENDING
                TrackingCue.KeepBodyStraight
            }
            highPlank && reachedForearms && calibratedHighPlank && canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = RepPhase.STANDING
                reachedForearms = false
                if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep
            }
            highPlank -> {
                phase = RepPhase.STANDING
                calibratedHighPlank = true
                reachedForearms = false
                TrackingCue.Ready
            }
            !calibratedHighPlank -> {
                phase = RepPhase.WAITING_FOR_BODY
                TrackingCue.StartInPlank
            }
            forearms -> {
                phase = RepPhase.BOTTOM
                reachedForearms = true
                TrackingCue.PressUp
            }
            phase == RepPhase.BOTTOM -> TrackingCue.PressUp
            else -> {
                phase = RepPhase.DESCENDING
                TrackingCue.LowerDown
            }
        }

        return output(cue, completedRep, reportedAngle, depthPercent)
    }

    private fun smooth(angle: Float): Float {
        val previous = smoothedAngle
        val next = if (previous == null) angle else previous + (angle - previous) * smoothing
        smoothedAngle = next
        return next
    }

    private fun canCount(timestampMillis: Long): Boolean {
        return lastRepAtMillis == Long.MIN_VALUE || timestampMillis - lastRepAtMillis >= debounceMillis
    }

    private fun bodyAligned(metrics: PoseMetrics): Boolean {
        val deviation = metrics.bodyLineDeviationRatio ?: return true
        return deviation <= maxBodyLineDeviationRatio
    }

    private fun depthScore(angle: Float): Float {
        return ((highPlankThreshold - angle) / (highPlankThreshold - forearmThreshold)).coerceIn(0f, 1f)
    }

    private fun PoseMetrics.depthPercent(): Int? {
        val angle = averageElbowAngle ?: return null
        return (depthScore(angle) * 100f).toInt().coerceIn(0, 100)
    }

    private fun output(cue: TrackingCue, completedRep: Boolean, angle: Float?, depthPercent: Int?): RepCounterOutput {
        return RepCounterOutput(
            repCount = reps,
            phase = phase,
            cue = cue,
            completedRep = completedRep,
            averageKneeAngle = angle,
            depthPercent = depthPercent,
        )
    }
}
