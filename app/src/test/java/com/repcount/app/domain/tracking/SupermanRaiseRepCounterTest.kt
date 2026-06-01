package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SupermanRaiseRepCounterTest {
    @Test
    fun countsRepAfterLiftAndReturnToFloor() {
        val counter = SupermanRaiseRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(partialLiftMetrics(), timestampMillis = 250)
        counter.process(topMetrics(), timestampMillis = 550)
        val output = counter.process(floorMetrics(), timestampMillis = 1_200)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialLiftWithoutLegExtension() {
        val counter = SupermanRaiseRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(upperOnlyLiftMetrics(), timestampMillis = 300)
        val output = counter.process(floorMetrics(), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun requiresFloorCalibrationBeforeCounting() {
        val counter = SupermanRaiseRepCounter(targetReps = 12)

        val top = counter.process(topMetrics(), timestampMillis = 0)
        val floor = counter.process(floorMetrics(), timestampMillis = 800)

        assertEquals(TrackingCue.LieDownToStart, top.cue)
        assertFalse(floor.completedRep)
        assertEquals(0, floor.repCount)
    }

    @Test
    fun doesNotCountUntilBothUpperBodyAndLegsReturnToFloor() {
        val counter = SupermanRaiseRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 400)
        val partialReturn = counter.process(upperOnlyLiftMetrics(), timestampMillis = 900)

        assertFalse(partialReturn.completedRep)
        assertEquals(0, partialReturn.repCount)
        assertEquals(TrackingCue.LowerDown, partialReturn.cue)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = SupermanRaiseRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 250)
        val first = counter.process(floorMetrics(), timestampMillis = 900)
        counter.process(topMetrics(), timestampMillis = 1_000)
        val jitter = counter.process(floorMetrics(), timestampMillis = 1_200)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = SupermanRaiseRepCounter(targetReps = 2)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(topMetrics(), timestampMillis = 300)
        counter.process(floorMetrics(), timestampMillis = 900)
        counter.process(topMetrics(), timestampMillis = 1_600)
        val output = counter.process(floorMetrics(), timestampMillis = 2_300)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    @Test
    fun ignoresFramesWithoutProneLandmarks() {
        val counter = SupermanRaiseRepCounter(targetReps = 12)

        val output = counter.process(PoseMetrics(averageKneeAngle = null, visible = true, confidence = 0.9f))

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
        assertEquals(TrackingCue.FullBodyInFrame, output.cue)
    }

    private fun floorMetrics(): PoseMetrics {
        return metrics(shoulderCenterY = 500f, ankleCenterY = 500f)
    }

    private fun partialLiftMetrics(): PoseMetrics {
        return metrics(shoulderCenterY = 465f, ankleCenterY = 480f)
    }

    private fun upperOnlyLiftMetrics(): PoseMetrics {
        return metrics(shoulderCenterY = 425f, ankleCenterY = 500f)
    }

    private fun topMetrics(): PoseMetrics {
        return metrics(shoulderCenterY = 425f, ankleCenterY = 460f)
    }

    private fun metrics(
        shoulderCenterY: Float,
        ankleCenterY: Float,
        hipCenterY: Float = 500f,
        bodyLength: Float = 700f,
    ): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            hipCenterY = hipCenterY,
            ankleCenterY = ankleCenterY,
            shoulderCenterY = shoulderCenterY,
            bodyLength = bodyLength,
        )
    }
}
