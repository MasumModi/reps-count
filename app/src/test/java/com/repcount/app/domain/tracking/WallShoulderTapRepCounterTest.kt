package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WallShoulderTapRepCounterTest {
    @Test
    fun countsAlternatingWallShoulderTapsAsIndividualReps() {
        val counter = WallShoulderTapRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val leftTap = counter.process(leftTapMetrics(bodyLineDeviationRatio = 0.45f), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 800)
        val rightTap = counter.process(rightTapMetrics(bodyLineDeviationRatio = 0.45f), timestampMillis = 1_200)

        assertTrue(leftTap.completedRep)
        assertEquals(1, leftTap.repCount)
        assertTrue(rightTap.completedRep)
        assertEquals(2, rightTap.repCount)
    }

    @Test
    fun doesNotCountWithoutTapDepth() {
        val counter = WallShoulderTapRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val output = counter.process(plankMetrics(), timestampMillis = 500)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun losingVisibilityClearsActiveTap() {
        val counter = WallShoulderTapRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        counter.process(leftTapMetrics(), timestampMillis = 400)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 700)
        val output = counter.process(leftTapMetrics(), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(1, output.repCount)
    }

    @Test
    fun debouncesFastSideChanges() {
        val counter = WallShoulderTapRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val first = counter.process(leftTapMetrics(), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 500)
        val jitter = counter.process(rightTapMetrics(), timestampMillis = 600)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = WallShoulderTapRepCounter(targetReps = 2)

        counter.process(plankMetrics(), timestampMillis = 0)
        counter.process(leftTapMetrics(), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 900)
        val output = counter.process(rightTapMetrics(), timestampMillis = 1_400)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    private fun plankMetrics(): PoseMetrics {
        return metrics(leftWristToRightShoulderRatio = 1.05f, rightWristToLeftShoulderRatio = 1.05f)
    }

    private fun leftTapMetrics(bodyLineDeviationRatio: Float = 0.08f): PoseMetrics {
        return metrics(
            leftWristToRightShoulderRatio = 0.22f,
            rightWristToLeftShoulderRatio = 1.05f,
            bodyLineDeviationRatio = bodyLineDeviationRatio,
        )
    }

    private fun rightTapMetrics(bodyLineDeviationRatio: Float = 0.08f): PoseMetrics {
        return metrics(
            leftWristToRightShoulderRatio = 1.05f,
            rightWristToLeftShoulderRatio = 0.22f,
            bodyLineDeviationRatio = bodyLineDeviationRatio,
        )
    }

    private fun metrics(
        leftWristToRightShoulderRatio: Float,
        rightWristToLeftShoulderRatio: Float,
        bodyLineDeviationRatio: Float = 0.08f,
    ): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            bodyLineDeviationRatio = bodyLineDeviationRatio,
            leftWristToRightShoulderRatio = leftWristToRightShoulderRatio,
            rightWristToLeftShoulderRatio = rightWristToLeftShoulderRatio,
        )
    }
}
