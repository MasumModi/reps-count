package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LegRaiseRepCounterTest {
    @Test
    fun countsRepAfterRaiseAndReturnToFloor() {
        val counter = LegRaiseRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(raisedMetrics(), timestampMillis = 500)
        val output = counter.process(floorMetrics(), timestampMillis = 1_100)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialLegRaise() {
        val counter = LegRaiseRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(partialMetrics(), timestampMillis = 300)
        val output = counter.process(floorMetrics(), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun losingVisibilityClearsPartialRaise() {
        val counter = LegRaiseRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(raisedMetrics(), timestampMillis = 300)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 600)
        val output = counter.process(floorMetrics(), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = LegRaiseRepCounter(targetReps = 12)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(raisedMetrics(), timestampMillis = 300)
        val first = counter.process(floorMetrics(), timestampMillis = 1_000)
        counter.process(raisedMetrics(), timestampMillis = 1_100)
        val jitter = counter.process(floorMetrics(), timestampMillis = 1_250)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = LegRaiseRepCounter(targetReps = 2)

        counter.process(floorMetrics(), timestampMillis = 0)
        counter.process(raisedMetrics(), timestampMillis = 300)
        counter.process(floorMetrics(), timestampMillis = 1_000)
        counter.process(raisedMetrics(), timestampMillis = 1_700)
        val output = counter.process(floorMetrics(), timestampMillis = 2_500)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    private fun floorMetrics(): PoseMetrics = metrics(ankleY = 520f)

    private fun partialMetrics(): PoseMetrics = metrics(ankleY = 350f)

    private fun raisedMetrics(): PoseMetrics = metrics(ankleY = 250f)

    private fun metrics(ankleY: Float): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            hipCenterY = 500f,
            ankleCenterY = ankleY,
            bodyLength = 1_000f,
        )
    }
}
