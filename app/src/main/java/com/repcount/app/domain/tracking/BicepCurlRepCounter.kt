package com.repcount.app.domain.tracking

class BicepCurlRepCounter(
    private val targetReps: Int,
    private val extendedThreshold: Float = 145f,
    private val curledThreshold: Float = 105f,
    private val extendedWristLiftThreshold: Float = -0.35f,
    private val curledWristLiftThreshold: Float = 0f,
    private val debounceMillis: Long = 500L,
    private val smoothing: Float = 0.35f,
) : ExerciseRepCounter {
    private var phase: RepPhase = RepPhase.WAITING_FOR_BODY
    private var reps: Int = 0
    private var lastRepAtMillis: Long = Long.MIN_VALUE
    private var paused: Boolean = false
    private var calibratedSides: Set<ArmSide> = emptySet()
    private var activeSide: ArmSide? = null
    private var reachedCurl: Boolean = false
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
        calibratedSides = emptySet()
        activeSide = null
        reachedCurl = false
        smoothedAngle = null
    }

    override fun process(metrics: PoseMetrics, timestampMillis: Long): RepCounterOutput {
        if (paused) {
            phase = RepPhase.PAUSED
            return output(TrackingCue.Paused, completedRep = false, angle = metrics.averageElbowAngle, depthPercent = metrics.depthPercent())
        }

        val armSignals = metrics.armCurlSignals()
        if (armSignals.isEmpty()) {
            resetTrackingState()
            return output(TrackingCue.KeepHandsInFrame, completedRep = false, angle = null, depthPercent = null)
        }
        if (activeSide != null && armSignals.none { it.side == activeSide }) {
            resetTrackingState()
            return output(
                cue = TrackingCue.KeepHandsInFrame,
                completedRep = false,
                angle = armSignals.averageAngle(),
                depthPercent = armSignals.depthPercent(),
            )
        }

        val reportedAngle = smooth(armSignals.averageAngle())
        val curlPercent = armSignals.depthPercent()
        val visibleActiveSide = activeSide?.let { side -> armSignals.firstOrNull { it.side == side } }
        val extendedSignals = armSignals.filter { it.isExtended() }
        val curledSignal = armSignals
            .filter { activeSide == null || it.side == activeSide }
            .filter { it.side in calibratedSides }
            .maxByOrNull { it.curlScore }
            ?.takeIf { it.isCurled() }

        var completedRep = false
        val cue = when {
            visibleActiveSide != null &&
                visibleActiveSide.isExtended() &&
                visibleActiveSide.side in calibratedSides &&
                reachedCurl &&
                canCount(timestampMillis) -> {
                reps += 1
                completedRep = true
                lastRepAtMillis = timestampMillis
                phase = RepPhase.STANDING
                activeSide = null
                reachedCurl = false
                if (reps >= targetReps) TrackingCue.SetComplete else TrackingCue.GoodRep
            }
            extendedSignals.isNotEmpty() -> {
                phase = RepPhase.STANDING
                calibratedSides = calibratedSides + extendedSignals.map { it.side }
                if (activeSide == null) {
                    reachedCurl = false
                }
                if (activeSide != null && extendedSignals.any { it.side == activeSide }) {
                    activeSide = null
                    reachedCurl = false
                }
                TrackingCue.Ready
            }
            calibratedSides.isEmpty() -> {
                phase = RepPhase.WAITING_FOR_BODY
                reachedCurl = false
                TrackingCue.LowerWithControl
            }
            curledSignal != null -> {
                phase = RepPhase.BOTTOM
                activeSide = curledSignal.side
                reachedCurl = true
                TrackingCue.LowerWithControl
            }
            phase == RepPhase.BOTTOM -> TrackingCue.LowerWithControl
            else -> {
                phase = RepPhase.DESCENDING
                TrackingCue.CurlUp
            }
        }

        return output(cue, completedRep, reportedAngle, curlPercent)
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

    private fun PoseMetrics.depthPercent(): Int? {
        return armCurlSignals().depthPercent()
    }

    private fun PoseMetrics.armCurlSignals(): List<ArmCurlSignal> {
        return listOfNotNull(
            armCurlSignal(ArmSide.LEFT, leftElbowAngle, leftWristAboveElbowRatio),
            armCurlSignal(ArmSide.RIGHT, rightElbowAngle, rightWristAboveElbowRatio),
        )
    }

    private fun armCurlSignal(side: ArmSide, angle: Float?, wristLiftRatio: Float?): ArmCurlSignal? {
        if (angle == null || wristLiftRatio == null) return null
        return ArmCurlSignal(
            side = side,
            angle = angle,
            wristLiftRatio = wristLiftRatio,
            curlScore = minOf(angleCurlScore(angle), wristCurlScore(wristLiftRatio)),
        )
    }

    private fun angleCurlScore(angle: Float): Float {
        return ((extendedThreshold - angle) / (extendedThreshold - curledThreshold)).coerceIn(0f, 1f)
    }

    private fun wristCurlScore(wristLiftRatio: Float): Float {
        return (
            (wristLiftRatio - extendedWristLiftThreshold) /
                (curledWristLiftThreshold - extendedWristLiftThreshold)
            ).coerceIn(0f, 1f)
    }

    private fun List<ArmCurlSignal>.averageAngle(): Float {
        return map { it.angle }.average().toFloat()
    }

    private fun List<ArmCurlSignal>.depthPercent(): Int? {
        if (isEmpty()) return null
        return (maxOf { it.curlScore } * 100f).toInt().coerceIn(0, 100)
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

    private fun ArmCurlSignal.isExtended(): Boolean {
        return angle >= extendedThreshold && wristLiftRatio <= extendedWristLiftThreshold
    }

    private fun ArmCurlSignal.isCurled(): Boolean {
        return angle <= curledThreshold && wristLiftRatio >= curledWristLiftThreshold
    }

    private enum class ArmSide {
        LEFT,
        RIGHT,
    }

    private data class ArmCurlSignal(
        val side: ArmSide,
        val angle: Float,
        val wristLiftRatio: Float,
        val curlScore: Float,
    )
}
