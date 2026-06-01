package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShoulderTapRepCounterTest {
    @Test
    fun countsAlternatingShoulderTapsAsIndividualReps() {
        val counter = ShoulderTapRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val leftTap = counter.process(leftTapMetrics(), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 800)
        val rightTap = counter.process(rightTapMetrics(), timestampMillis = 1_200)

        assertTrue(leftTap.completedRep)
        assertEquals(1, leftTap.repCount)
        assertTrue(rightTap.completedRep)
        assertEquals(2, rightTap.repCount)
    }

    @Test
    fun requiresPlankCalibrationBeforeCounting() {
        val counter = ShoulderTapRepCounter(targetReps = 12)

        val tap = counter.process(leftTapMetrics(), timestampMillis = 0)
        val plank = counter.process(plankMetrics(), timestampMillis = 500)

        assertEquals(TrackingCue.StartInPlank, tap.cue)
        assertFalse(tap.completedRep)
        assertEquals(TrackingCue.Ready, plank.cue)
        assertEquals(0, plank.repCount)
    }

    @Test
    fun doesNotCountSameHeldTapMoreThanOnce() {
        val counter = ShoulderTapRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val first = counter.process(leftTapMetrics(), timestampMillis = 400)
        val held = counter.process(leftTapMetrics(), timestampMillis = 900)

        assertTrue(first.completedRep)
        assertFalse(held.completedRep)
        assertEquals(1, held.repCount)
    }

    @Test
    fun requiresAlternatingSidesAfterRelease() {
        val counter = ShoulderTapRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        counter.process(leftTapMetrics(), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 800)
        val repeatedSide = counter.process(leftTapMetrics(), timestampMillis = 1_200)

        assertFalse(repeatedSide.completedRep)
        assertEquals(1, repeatedSide.repCount)
        assertEquals(TrackingCue.AlternateSides, repeatedSide.cue)
    }

    @Test
    fun rejectsTapWhenBodyLineSags() {
        val counter = ShoulderTapRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val output = counter.process(leftTapMetrics(bodyLineDeviationRatio = 0.32f), timestampMillis = 400)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.KeepBodyStraight, output.cue)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = ShoulderTapRepCounter(targetReps = 2)

        counter.process(plankMetrics(), timestampMillis = 0)
        counter.process(leftTapMetrics(), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 900)
        val output = counter.process(rightTapMetrics(), timestampMillis = 1_400)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    @Test
    fun ignoresFramesWithoutVisibleWrists() {
        val counter = ShoulderTapRepCounter(targetReps = 12)

        val output = counter.process(
            PoseMetrics(
                averageKneeAngle = null,
                visible = true,
                confidence = 0.9f,
                bodyLineDeviationRatio = 0.08f,
            ),
        )

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.FullBodyInFrame, output.cue)
    }

    private fun plankMetrics(bodyLineDeviationRatio: Float = 0.08f): PoseMetrics {
        return metrics(
            leftWristToRightShoulderRatio = 1.05f,
            rightWristToLeftShoulderRatio = 1.05f,
            bodyLineDeviationRatio = bodyLineDeviationRatio,
        )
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
        bodyLineDeviationRatio: Float,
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
