package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlankUpDownRepCounterTest {
    @Test
    fun countsRepAfterForearmPlankAndReturnToHighPlank() {
        val counter = PlankUpDownRepCounter(targetReps = 12)

        counter.process(highPlankMetrics(), timestampMillis = 0)
        counter.process(forearmMetrics(), timestampMillis = 500)
        val output = counter.process(highPlankMetrics(), timestampMillis = 1_100)

        assertTrue(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.GoodRep, output.cue)
    }

    @Test
    fun doesNotCountPartialDrop() {
        val counter = PlankUpDownRepCounter(targetReps = 12)

        counter.process(highPlankMetrics(), timestampMillis = 0)
        counter.process(partialMetrics(), timestampMillis = 300)
        val output = counter.process(highPlankMetrics(), timestampMillis = 900)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun losingVisibilityClearsPartialDrop() {
        val counter = PlankUpDownRepCounter(targetReps = 12)

        counter.process(highPlankMetrics(), timestampMillis = 0)
        counter.process(forearmMetrics(), timestampMillis = 300)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 600)
        val output = counter.process(highPlankMetrics(), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        val counter = PlankUpDownRepCounter(targetReps = 12)

        counter.process(highPlankMetrics(), timestampMillis = 0)
        counter.process(forearmMetrics(), timestampMillis = 300)
        val first = counter.process(highPlankMetrics(), timestampMillis = 1_000)
        counter.process(forearmMetrics(), timestampMillis = 1_100)
        val jitter = counter.process(highPlankMetrics(), timestampMillis = 1_250)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = PlankUpDownRepCounter(targetReps = 2)

        counter.process(highPlankMetrics(), timestampMillis = 0)
        counter.process(forearmMetrics(), timestampMillis = 300)
        counter.process(highPlankMetrics(), timestampMillis = 1_000)
        counter.process(forearmMetrics(), timestampMillis = 1_700)
        val output = counter.process(highPlankMetrics(), timestampMillis = 2_500)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    private fun highPlankMetrics(): PoseMetrics = metrics(elbowAngle = 170f)

    private fun partialMetrics(): PoseMetrics = metrics(elbowAngle = 132f)

    private fun forearmMetrics(): PoseMetrics = metrics(elbowAngle = 95f)

    private fun metrics(elbowAngle: Float): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            averageElbowAngle = elbowAngle,
            bodyLineDeviationRatio = 0.08f,
        )
    }
}
