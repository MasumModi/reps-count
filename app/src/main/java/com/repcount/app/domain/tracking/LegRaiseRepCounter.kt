package com.repcount.app.domain.tracking

class LegRaiseRepCounter(
    private val targetReps: Int,
    private val downThresholdRatio: Float = 0.04f,
    private val raisedThresholdRatio: Float = 0.22f,
    private val debounceMillis: Long = 550L,
    private val smoothing: Float = 0.35f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedDown: Boolean = false
    private var reachedRaised: Boolean = false
    private var smoothedLiftRatio: Float? = null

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
        calibratedDown = false
        reachedRaised = false
        smoothedLiftRatio = null
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, depthPercent = metrics.depthPercent())
        }

        val rawLiftRatio = legLiftRatio(metrics)
        if (!metrics.visible || rawLiftRatio == null) {
            resetTrackingState()
            return output(TrackingCue.FullBodyInFrame, completedRep = false, depthPercent = null)
        }

        val reportedLiftRatio = smooth(rawLiftRatio)
        val depthScore = depthScore(reportedLiftRatio)
        val depthPercent = (depthScore * 100f).toInt().coerceIn(0, 100)
        val down = rawLiftRatio <= downThresholdRatio
        val raised = rawLiftRatio >= raisedThresholdRatio

        var completedRep = false
        val cue = when {
            down && reachedRaised && calibratedDown && canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = RepPhase.STANDING
                reachedRaised = false
                if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep
            }
            down -> {
                phase = RepPhase.STANDING
                calibratedDown = true
                reachedRaised = false
                TrackingCue.Ready
            }
            !calibratedDown -> {
                phase = RepPhase.WAITING_FOR_BODY
                TrackingCue.LieDownToStart
            }
            raised -> {
                phase = RepPhase.BOTTOM
                reachedRaised = true
                TrackingCue.LowerLegs
            }
            phase == RepPhase.BOTTOM -> TrackingCue.LowerLegs
            else -> {
                phase = RepPhase.DESCENDING
                TrackingCue.RaiseLegs
            }
        }

        return output(cue, completedRep, depthPercent)
    }

    private fun smooth(liftRatio: Float): Float {
        val previous = smoothedLiftRatio
        val next = if (previous == null) liftRatio else previous + (liftRatio - previous) * smoothing
        smoothedLiftRatio = next
        return next
    }

    private fun canCount(timestampMillis: Long): Boolean {
        return lastRepAtMillis == Long.MIN_VALUE || timestampMillis - lastRepAtMillis >= debounceMillis
    }

    private fun depthScore(liftRatio: Float): Float {
        return ((liftRatio - downThresholdRatio) / (raisedThresholdRatio - downThresholdRatio)).coerceIn(0f, 1f)
    }

    private fun legLiftRatio(metrics: PoseMetrics): Float? {
        val hipY = metrics.hipCenterY ?: return null
        val ankleY = metrics.ankleCenterY ?: return null
        val bodyLength = metrics.bodyLength ?: return null
        return ((hipY - ankleY) / bodyLength.coerceAtLeast(1f)).coerceAtLeast(0f)
    }

    private fun PoseMetrics.depthPercent(): Int? {
        val liftRatio = legLiftRatio(this) ?: return null
        return (depthScore(liftRatio) * 100f).toInt().coerceIn(0, 100)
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
}
