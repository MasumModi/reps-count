package com.repcount.app.domain.tracking

class SupermanRaiseRepCounter(
    private val targetReps: Int,
    private val floorThresholdRatio: Float = 0.035f,
    private val shoulderLiftThresholdRatio: Float = 0.09f,
    private val ankleLiftThresholdRatio: Float = 0.045f,
    private val debounceMillis: Long = 550L,
    private val smoothing: Float = 0.35f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedFloor: Boolean = false
    private var reachedLift: Boolean = false
    private var smoothedLiftScore: Float? = null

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
        calibratedFloor = false
        reachedLift = false
        smoothedLiftScore = null
    }

    fun process(pose: BodyPose, timestampMillis: Long = System.currentTimeMillis()): RepCounterOutput {
        return process(pose.toMetrics(), timestampMillis)
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, depthPercent = metrics.depthPercent())
        }

        val lift = lift(metrics)
        if (!metrics.visible || lift == null) {
            resetTrackingState()
            return output(TrackingCue.FullBodyInFrame, completedRep = false, depthPercent = null)
        }

        val reportedScore = smooth(lift.score)
        val depthPercent = (reportedScore * 100f).toInt().coerceIn(0, 100)
        val floor = lift.shoulderLiftRatio <= floorThresholdRatio &&
            lift.ankleLiftRatio <= floorThresholdRatio
        val raised = lift.shoulderLiftRatio >= shoulderLiftThresholdRatio &&
            lift.ankleLiftRatio >= ankleLiftThresholdRatio

        var completedRep = false
        val cue = when {
            floor && reachedLift && calibratedFloor && canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = RepPhase.STANDING
                reachedLift = false
                if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep
            }
            floor -> {
                phase = RepPhase.STANDING
                calibratedFloor = true
                reachedLift = false
                TrackingCue.Ready
            }
            !calibratedFloor -> {
                phase = RepPhase.WAITING_FOR_BODY
                TrackingCue.LieDownToStart
            }
            raised -> {
                phase = RepPhase.BOTTOM
                reachedLift = true
                TrackingCue.LowerDown
            }
            phase == RepPhase.BOTTOM -> {
                TrackingCue.LowerDown
            }
            else -> {
                phase = RepPhase.DESCENDING
                TrackingCue.LiftUp
            }
        }

        return output(cue, completedRep, depthPercent)
    }

    private fun smooth(score: Float): Float {
        val previous = smoothedLiftScore
        val next = if (previous == null) score else previous + (score - previous) * smoothing
        smoothedLiftScore = next
        return next
    }

    private fun canCount(timestampMillis: Long): Boolean {
        return lastRepAtMillis == Long.MIN_VALUE || timestampMillis - lastRepAtMillis >= debounceMillis
    }

    private fun lift(metrics: PoseMetrics): SupermanLift? {
        val shoulderY = metrics.shoulderCenterY ?: return null
        val hipY = metrics.hipCenterY ?: return null
        val ankleY = metrics.ankleCenterY ?: return null
        val bodyLength = metrics.bodyLength ?: return null
        val denominator = bodyLength.coerceAtLeast(1f)
        val shoulderLift = ((hipY - shoulderY) / denominator).coerceAtLeast(0f)
        val ankleLift = ((hipY - ankleY) / denominator).coerceAtLeast(0f)
        val shoulderScore = shoulderLift / shoulderLiftThresholdRatio
        val ankleScore = ankleLift / ankleLiftThresholdRatio
        return SupermanLift(
            shoulderLiftRatio = shoulderLift,
            ankleLiftRatio = ankleLift,
            score = minOf(shoulderScore, ankleScore).coerceIn(0f, 1f),
        )
    }

    private fun PoseMetrics.depthPercent(): Int? {
        val lift = lift(this) ?: return null
        return (lift.score * 100f).toInt().coerceIn(0, 100)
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

    private data class SupermanLift(
        val shoulderLiftRatio: Float,
        val ankleLiftRatio: Float,
        val score: Float,
    )
}
