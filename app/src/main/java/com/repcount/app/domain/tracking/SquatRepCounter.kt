package com.repcount.app.domain.tracking

enum class SquatPhase {
    WAITING_FOR_BODY,
    STANDING,
    DESCENDING,
    BOTTOM,
    PAUSED,
}

data class RepCounterOutput(
    val repCount: Int,
    val phase: SquatPhase,
    val message: String,
    val completedRep: Boolean,
    val averageKneeAngle: Float?,
    val depthPercent: Int?,
)

class SquatRepCounter(
    private val targetReps: Int,
    private val standingThreshold: Float = 160f,
    private val bottomThreshold: Float = 115f,
    private val debounceMillis: Long = 550L,
    private val smoothing: Float = 0.35f,
    private val minHipDropRatio: Float = 0.12f,
    private val bottomHipToKneeRatio: Float = 0.55f,
) {
    private var phase: SquatPhase = SquatPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedStanding: Boolean = false
    private var reachedDepth: Boolean = false
    private var smoothedAngle: Float? = null
    private var standingHipY: Float? = null
    private var standingBodyHeight: Float? = null
    private var standingHipToKneeRatio: Float? = null

    fun pause() {
        paused = true
    }

    fun resume() {
        paused = false
        if (phase == SquatPhase.PAUSED) {
            phase = SquatPhase.WAITING_FOR_BODY
        }
    }

    fun reset() {
        reps = 0
        lastRepAtMillis = Long.MIN_VALUE
        paused = false
        resetTrackingState()
    }

    fun resetTrackingState() {
        phase = SquatPhase.WAITING_FOR_BODY
        calibratedStanding = false
        reachedDepth = false
        smoothedAngle = null
        standingHipY = null
        standingBodyHeight = null
        standingHipToKneeRatio = null
    }

    fun process(pose: BodyPose, timestampMillis: Long = System.currentTimeMillis()): RepCounterOutput {
        return process(pose.toMetrics(), timestampMillis)
    }

    fun process(metrics: PoseMetrics, timestampMillis: Long = System.currentTimeMillis()): RepCounterOutput {
        if (paused) {
            phase = SquatPhase.PAUSED
            return output("Paused", completedRep = false, angle = metrics.averageKneeAngle, depthPercent = metrics.depthPercent())
        }
        val rawAngle = metrics.averageKneeAngle
        if (!metrics.visible || rawAngle == null) {
            resetTrackingState()
            return output("Full body in frame", completedRep = false, angle = null, depthPercent = null)
        }
        val angle = rawAngle
        val reportedAngle = smooth(rawAngle)
        val depthScore = depthScore(metrics, angle)
        val depthPercent = (depthScore * 100f).toInt().coerceIn(0, 100)
        val standing = isStanding(metrics, angle)
        val bottom = isBottom(metrics, angle, depthScore)

        var completedRep = false
        val message = when {
            standing && reachedDepth && calibratedStanding && canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = SquatPhase.STANDING
                reachedDepth = false
                updateStandingBaseline(metrics)
                if (reps >= targetReps) "Set complete" else "Good rep"
            }
            standing -> {
                phase = SquatPhase.STANDING
                calibratedStanding = true
                reachedDepth = false
                updateStandingBaseline(metrics)
                "Ready"
            }
            !calibratedStanding -> {
                phase = SquatPhase.WAITING_FOR_BODY
                "Stand tall"
            }
            bottom -> {
                phase = SquatPhase.BOTTOM
                reachedDepth = true
                "Drive up"
            }
            phase == SquatPhase.STANDING || phase == SquatPhase.DESCENDING -> {
                phase = SquatPhase.DESCENDING
                "Go lower"
            }
            phase == SquatPhase.BOTTOM -> {
                "Drive up"
            }
            else -> {
                phase = SquatPhase.DESCENDING
                "Go lower"
            }
        }
        return output(message, completedRep, reportedAngle, depthPercent)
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
            (calibratedStanding && angle >= 140f && hipDropRatio != null && hipDropRatio <= 0.055f)
    }

    private fun isBottom(metrics: PoseMetrics, angle: Float, depthScore: Float): Boolean {
        val hipToKneeRatio = metrics.hipToKneeRatio
        val hipDropRatio = hipDropRatio(metrics)
        return angle <= bottomThreshold ||
            (hipDropRatio != null && hipDropRatio >= minHipDropRatio) ||
            (hipToKneeRatio != null && hipToKneeRatio <= bottomHipToKneeRatio) ||
            depthScore >= 0.92f
    }

    private fun updateStandingBaseline(metrics: PoseMetrics) {
        val hipY = metrics.hipCenterY ?: return
        val bodyHeight = metrics.bodyHeight?.coerceAtLeast(1f) ?: return
        val hipToKneeRatio = metrics.hipToKneeRatio
        standingHipY = standingHipY?.let { it + (hipY - it) * 0.08f } ?: hipY
        standingBodyHeight = standingBodyHeight?.let { it + (bodyHeight - it) * 0.08f } ?: bodyHeight
        if (hipToKneeRatio != null) {
            standingHipToKneeRatio = standingHipToKneeRatio?.let { it + (hipToKneeRatio - it) * 0.08f } ?: hipToKneeRatio
        }
    }

    private fun depthScore(metrics: PoseMetrics, angle: Float): Float {
        val angleScore = ((standingThreshold - angle) / (standingThreshold - bottomThreshold)).coerceIn(0f, 1f)
        val hipDropScore = (hipDropRatio(metrics)?.div(minHipDropRatio) ?: 0f).coerceIn(0f, 1f)
        val ratioScore = hipToKneeScore(metrics)
        return maxOf(angleScore, hipDropScore, ratioScore)
    }

    private fun hipDropRatio(metrics: PoseMetrics): Float? {
        val baselineHip = standingHipY ?: return null
        val bodyHeight = standingBodyHeight ?: metrics.bodyHeight ?: return null
        val hipY = metrics.hipCenterY ?: return null
        return ((hipY - baselineHip) / bodyHeight.coerceAtLeast(1f)).coerceAtLeast(0f)
    }

    private fun hipToKneeScore(metrics: PoseMetrics): Float {
        val standingRatio = standingHipToKneeRatio ?: return 0f
        val currentRatio = metrics.hipToKneeRatio ?: return 0f
        val denominator = (standingRatio - bottomHipToKneeRatio).coerceAtLeast(0.1f)
        return ((standingRatio - currentRatio) / denominator).coerceIn(0f, 1f)
    }

    private fun PoseMetrics.depthPercent(): Int? {
        val angle = averageKneeAngle ?: return null
        return (depthScore(this, angle) * 100f).toInt().coerceIn(0, 100)
    }

    private fun output(message: String, completedRep: Boolean, angle: Float?, depthPercent: Int?): RepCounterOutput {
        return RepCounterOutput(
            repCount = reps,
            phase = phase,
            message = message,
            completedRep = completedRep,
            averageKneeAngle = angle,
            depthPercent = depthPercent,
        )
    }
}
