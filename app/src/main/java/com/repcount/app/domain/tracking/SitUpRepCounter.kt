package com.repcount.app.domain.tracking

class SitUpRepCounter(
    private val targetReps: Int,
    private val downThresholdRatio: Float = 0.12f,
    private val topThresholdRatio: Float = 0.34f,
    private val debounceMillis: Long = 550L,
    private val smoothing: Float = 0.35f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedDown: Boolean = false
    private var reachedTop: Boolean = false
    private var smoothedRiseRatio: Float? = null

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
        reachedTop = false
        smoothedRiseRatio = null
    }

    fun process(pose: BodyPose, timestampMillis: Long = System.currentTimeMillis()): RepCounterOutput {
        return process(pose.toMetrics(), timestampMillis)
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, depthPercent = metrics.depthPercent())
        }

        val rawRiseRatio = torsoRiseRatio(metrics)
        if (!metrics.visible || rawRiseRatio == null) {
            resetTrackingState()
            return output(TrackingCue.FullBodyInFrame, completedRep = false, depthPercent = null)
        }

        val reportedRiseRatio = smooth(rawRiseRatio)
        val depthScore = depthScore(reportedRiseRatio)
        val depthPercent = (depthScore * 100f).toInt().coerceIn(0, 100)
        val down = rawRiseRatio <= downThresholdRatio
        val top = rawRiseRatio >= topThresholdRatio

        var completedRep = false
        val cue = when {
            down && reachedTop && calibratedDown && canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = RepPhase.STANDING
                reachedTop = false
                if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep
            }
            down -> {
                phase = RepPhase.STANDING
                calibratedDown = true
                reachedTop = false
                TrackingCue.Ready
            }
            !calibratedDown -> {
                phase = RepPhase.WAITING_FOR_BODY
                TrackingCue.LieDownToStart
            }
            top -> {
                phase = RepPhase.BOTTOM
                reachedTop = true
                TrackingCue.LowerDown
            }
            phase == RepPhase.BOTTOM -> {
                TrackingCue.LowerDown
            }
            else -> {
                phase = RepPhase.DESCENDING
                TrackingCue.SitUp
            }
        }

        return output(cue, completedRep, depthPercent)
    }

    private fun smooth(riseRatio: Float): Float {
        val previous = smoothedRiseRatio
        val next = if (previous == null) riseRatio else previous + (riseRatio - previous) * smoothing
        smoothedRiseRatio = next
        return next
    }

    private fun canCount(timestampMillis: Long): Boolean {
        return lastRepAtMillis == Long.MIN_VALUE || timestampMillis - lastRepAtMillis >= debounceMillis
    }

    private fun depthScore(riseRatio: Float): Float {
        return ((riseRatio - downThresholdRatio) / (topThresholdRatio - downThresholdRatio)).coerceIn(0f, 1f)
    }

    private fun torsoRiseRatio(metrics: PoseMetrics): Float? {
        val shoulderY = metrics.shoulderCenterY ?: return null
        val hipY = metrics.hipCenterY ?: return null
        val bodyHeight = metrics.bodyHeight ?: return null
        return ((hipY - shoulderY) / bodyHeight.coerceAtLeast(1f)).coerceAtLeast(0f)
    }

    private fun PoseMetrics.depthPercent(): Int? {
        val riseRatio = torsoRiseRatio(this) ?: return null
        return (depthScore(riseRatio) * 100f).toInt().coerceIn(0, 100)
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
