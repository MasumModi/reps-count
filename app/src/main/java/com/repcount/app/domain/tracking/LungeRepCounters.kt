package com.repcount.app.domain.tracking

class LungeRepCounter(targetReps: Int) : ExerciseRepCounter by SingleLegSquatRepCounter(
    targetReps = targetReps,
)

class ReverseLungeRepCounter(targetReps: Int) : ExerciseRepCounter by SingleLegSquatRepCounter(
    targetReps = targetReps,
)

class SplitSquatRepCounter(targetReps: Int) : ExerciseRepCounter by SingleLegSquatRepCounter(
    targetReps = targetReps,
    standingThreshold = 148f,
    returnThreshold = 138f,
    minHipDropRatio = 0.09f,
)

private class SingleLegSquatRepCounter(
    private val targetReps: Int,
    private val standingThreshold: Float = 155f,
    private val returnThreshold: Float = 142f,
    private val bottomThreshold: Float = 112f,
    private val debounceMillis: Long = 550L,
    private val smoothing: Float = 0.35f,
    private val minHipDropRatio: Float = 0.11f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedStanding: Boolean = false
    private var reachedDepth: Boolean = false
    private var smoothedAngle: Float? = null
    private var standingHipY: Float? = null
    private var standingBodyHeight: Float? = null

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
        calibratedStanding = false
        reachedDepth = false
        smoothedAngle = null
        standingHipY = null
        standingBodyHeight = null
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, angle = metrics.lungeKneeAngle(), depthPercent = metrics.depthPercent())
        }

        val rawAngle = metrics.lungeKneeAngle()
        if (!metrics.visible || rawAngle == null) {
            resetTrackingState()
            return output(TrackingCue.FullBodyInFrame, completedRep = false, angle = null, depthPercent = null)
        }

        val angle = rawAngle
        val reportedAngle = smooth(rawAngle)
        val depthScore = depthScore(metrics, angle)
        val depthPercent = (depthScore * 100f).toInt().coerceIn(0, 100)
        val standing = isStanding(metrics, angle)
        val bottom = angle <= bottomThreshold || depthScore >= 0.92f

        var completedRep = false
        val cue = when {
            standing && reachedDepth && calibratedStanding && canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = RepPhase.STANDING
                reachedDepth = false
                updateStandingBaseline(metrics)
                if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep
            }
            standing -> {
                phase = RepPhase.STANDING
                calibratedStanding = true
                reachedDepth = false
                updateStandingBaseline(metrics)
                TrackingCue.Ready
            }
            !calibratedStanding -> {
                phase = RepPhase.WAITING_FOR_BODY
                TrackingCue.StandTall
            }
            bottom -> {
                phase = RepPhase.BOTTOM
                reachedDepth = true
                TrackingCue.DriveUp
            }
            phase == RepPhase.BOTTOM -> TrackingCue.DriveUp
            else -> {
                phase = RepPhase.DESCENDING
                TrackingCue.GoLower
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

    private fun isStanding(metrics: PoseMetrics, angle: Float): Boolean {
        val hipDropRatio = hipDropRatio(metrics)
        return angle >= standingThreshold ||
            (calibratedStanding && angle >= returnThreshold && hipDropRatio != null && hipDropRatio <= 0.055f)
    }

    private fun updateStandingBaseline(metrics: PoseMetrics) {
        val hipY = metrics.hipCenterY ?: return
        val bodyHeight = metrics.bodyHeight?.coerceAtLeast(1f) ?: return
        standingHipY = standingHipY?.let { it + (hipY - it) * 0.08f } ?: hipY
        standingBodyHeight = standingBodyHeight?.let { it + (bodyHeight - it) * 0.08f } ?: bodyHeight
    }

    private fun depthScore(metrics: PoseMetrics, angle: Float): Float {
        val angleScore = ((standingThreshold - angle) / (standingThreshold - bottomThreshold)).coerceIn(0f, 1f)
        val hipDropScore = (hipDropRatio(metrics)?.div(minHipDropRatio) ?: 0f).coerceIn(0f, 1f)
        return maxOf(angleScore, hipDropScore)
    }

    private fun hipDropRatio(metrics: PoseMetrics): Float? {
        val baselineHip = standingHipY ?: return null
        val bodyHeight = standingBodyHeight ?: metrics.bodyHeight ?: return null
        val hipY = metrics.hipCenterY ?: return null
        return ((hipY - baselineHip) / bodyHeight.coerceAtLeast(1f)).coerceAtLeast(0f)
    }

    private fun PoseMetrics.depthPercent(): Int? {
        val angle = lungeKneeAngle() ?: return null
        return (depthScore(this, angle) * 100f).toInt().coerceIn(0, 100)
    }

    private fun PoseMetrics.lungeKneeAngle(): Float? {
        return listOfNotNull(leftKneeAngle, rightKneeAngle, averageKneeAngle).minOrNull()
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
