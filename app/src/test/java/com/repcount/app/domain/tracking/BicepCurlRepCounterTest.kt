package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BicepCurlRepCounterTest {
    @Test
    fun countsRepWithUpperBodyOnlyAfterHandsCurlAndReturnToExtendedArms() {
        val counter = BicepCurlRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 160f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 105f), timestampMillis = 300)
        counter.process(metrics(elbowAngle = 62f), timestampMillis = 650)
        val output = counter.process(metrics(elbowAngle = 152f), timestampMillis = 1_200)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountWhenElbowBendsWithoutHandCurlingUp() {
        val counter = BicepCurlRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 160f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 92f, wristAboveElbowRatio = -0.3f), timestampMillis = 300)
        val output = counter.process(metrics(elbowAngle = 152f), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun requiresExtendedArmsBeforeCounting() {
        val counter = BicepCurlRepCounter(targetReps = 12)

        val curled = counter.process(metrics(elbowAngle = 62f, wristAboveElbowRatio = 0.55f), timestampMillis = 0)
        val extended = counter.process(metrics(elbowAngle = 152f), timestampMillis = 800)

        assertEquals(TrackingCue.LowerWithControl, curled.cue)
        assertFalse(extended.completedRep)
        assertEquals(0, extended.repCount)
    }

    @Test
    fun doesNotCountTorsoBendWithHandsHanging() {
        val counter = BicepCurlRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 160f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 62f, wristAboveElbowRatio = -0.8f), timestampMillis = 600)
        val output = counter.process(metrics(elbowAngle = 152f), timestampMillis = 1_200)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.Ready, output.cue)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = BicepCurlRepCounter(targetReps = 12)

        counter.process(metrics(elbowAngle = 160f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 62f), timestampMillis = 300)
        val first = counter.process(metrics(elbowAngle = 152f), timestampMillis = 900)
        counter.process(metrics(elbowAngle = 62f), timestampMillis = 1_000)
        val jitter = counter.process(metrics(elbowAngle = 152f), timestampMillis = 1_200)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = BicepCurlRepCounter(targetReps = 2)

        counter.process(metrics(elbowAngle = 160f), timestampMillis = 0)
        counter.process(metrics(elbowAngle = 62f), timestampMillis = 300)
        counter.process(metrics(elbowAngle = 152f), timestampMillis = 900)
        counter.process(metrics(elbowAngle = 62f), timestampMillis = 1_500)
        val output = counter.process(metrics(elbowAngle = 152f), timestampMillis = 2_200)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    @Test
    fun ignoresFramesWithoutVisibleElbows() {
        val counter = BicepCurlRepCounter(targetReps = 12)

        val output = counter.process(PoseMetrics(averageKneeAngle = null, visible = true, confidence = 0.9f))

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.KeepHandsInFrame, output.cue)
    }

    private fun metrics(
        elbowAngle: Float,
        wristAboveElbowRatio: Float = wristLiftFor(elbowAngle),
    ): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = false,
            confidence = 0.9f,
            averageElbowAngle = elbowAngle,
            leftElbowAngle = elbowAngle,
            leftWristAboveElbowRatio = wristAboveElbowRatio,
        )
    }

    private fun wristLiftFor(elbowAngle: Float): Float {
        return when {
            elbowAngle >= 145f -> -0.8f
            elbowAngle <= 105f -> 0.45f
            else -> -0.1f
        }
    }
}
