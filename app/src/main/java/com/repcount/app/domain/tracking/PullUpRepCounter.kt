package com.repcount.app.domain.tracking

class PullUpRepCounter(
    private val targetReps: Int,
    private val hangThreshold: Float = 155f,
    private val topThreshold: Float = 105f,
    private val minHandsOverShouldersRatio: Float = 0.08f,
    private val debounceMillis: Long = 600L,
    private val smoothing: Float = 0.35f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedHang: Boolean = false
    private var reachedTop: Boolean = false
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
        calibratedHang = false
        reachedTop = false
        smoothedAngle = null
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, angle = metrics.averageElbowAngle, depthPercent = metrics.depthPercent())
        }

        val rawAngle = metrics.averageElbowAngle
        val handsOverhead = metrics.handsOverShouldersRatio
        if (!metrics.visible || rawAngle == null || handsOverhead == null) {
            resetTrackingState()
            return output(TrackingCue.FullBodyInFrame, completedRep = false, angle = null, depthPercent = null)
        }

        val angle = rawAngle
        val reportedAngle = smooth(rawAngle)
        val depthScore = depthScore(angle)
        val depthPercent = (depthScore * 100f).toInt().coerceIn(0, 100)
        val gripOverhead = handsOverhead >= minHandsOverShouldersRatio
        val hanging = gripOverhead && angle >= hangThreshold
        val top = gripOverhead && angle <= topThreshold

        var completedRep = false
        val cue = when {
            !gripOverhead -> {
                phase = RepPhase.WAITING_FOR_BODY
                reachedTop = false
                TrackingCue.ReachOverhead
            }
            hanging && reachedTop && calibratedHang && canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = RepPhase.STANDING
                reachedTop = false
                if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep
            }
            hanging -> {
                phase = RepPhase.STANDING
                calibratedHang = true
                reachedTop = false
                TrackingCue.Ready
            }
            !calibratedHang -> {
                phase = RepPhase.WAITING_FOR_BODY
                TrackingCue.HangToStart
            }
            top -> {
                phase = RepPhase.BOTTOM
                reachedTop = true
                TrackingCue.LowerDown
            }
            phase == RepPhase.BOTTOM -> TrackingCue.LowerDown
            else -> {
                phase = RepPhase.DESCENDING
                TrackingCue.PullUp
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

    private fun depthScore(angle: Float): Float {
        return ((hangThreshold - angle) / (hangThreshold - topThreshold)).coerceIn(0f, 1f)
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
