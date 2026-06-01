package com.repcount.app.domain.tracking

class TricepsDipRepCounter(
    private val targetReps: Int,
    private val topThreshold: Float = 150f,
    private val bottomThreshold: Float = 105f,
    private val debounceMillis: Long = 500L,
    private val smoothing: Float = 0.35f,
    private val minUprightTorsoRatio: Float = 0.12f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedTop: Boolean = false
    private var reachedDepth: Boolean = false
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
        calibratedTop = false
        reachedDepth = false
        smoothedAngle = null
    }

    fun process(pose: BodyPose, timestampMillis: Long = System.currentTimeMillis()): RepCounterOutput {
        return process(pose.toMetrics(), timestampMillis)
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
        val atTop = angle >= topThreshold
        val atBottom = angle <= bottomThreshold || depthScore >= 0.92f
        val torsoUpright = torsoUpright(metrics)

        var completedRep = false
        val cue = when {
            atTop && reachedDepth && calibratedTop && torsoUpright && canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = RepPhase.STANDING
                reachedDepth = false
                if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep
            }
            !torsoUpright -> {
                phase = if (phase == RepPhase.BOTTOM) RepPhase.BOTTOM else RepPhase.DESCENDING
                TrackingCue.KeepChestUp
            }
            atTop -> {
                phase = RepPhase.STANDING
                calibratedTop = true
                reachedDepth = false
                TrackingCue.Ready
            }
            !calibratedTop -> {
                phase = RepPhase.WAITING_FOR_BODY
                TrackingCue.LockOutAtTop
            }
            atBottom -> {
                phase = RepPhase.BOTTOM
                reachedDepth = true
                TrackingCue.PressUp
            }
            phase == RepPhase.STANDING || phase == RepPhase.DESCENDING -> {
                phase = RepPhase.DESCENDING
                TrackingCue.LowerDown
            }
            phase == RepPhase.BOTTOM -> {
                TrackingCue.PressUp
            }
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

    private fun torsoUpright(metrics: PoseMetrics): Boolean {
        val shoulderY = metrics.shoulderCenterY ?: return true
        val hipY = metrics.hipCenterY ?: return true
        val bodyHeight = metrics.bodyHeight ?: return true
        return (hipY - shoulderY) / bodyHeight.coerceAtLeast(1f) >= minUprightTorsoRatio
    }

    private fun depthScore(angle: Float): Float {
        return ((topThreshold - angle) / (topThreshold - bottomThreshold)).coerceIn(0f, 1f)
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
