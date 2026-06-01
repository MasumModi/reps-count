package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MountainClimberRepCounterTest {
    @Test
    fun countsAlternatingKneeDrivesAsIndividualReps() {
        val counter = MountainClimberRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val leftDrive = counter.process(leftDriveMetrics(), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 800)
        val rightDrive = counter.process(rightDriveMetrics(), timestampMillis = 1_200)

        assertTrue(leftDrive.completedRep)
        assertEquals(1, leftDrive.repCount)
        assertTrue(rightDrive.completedRep)
        assertEquals(2, rightDrive.repCount)
    }

    @Test
    fun doesNotCountPartialKneeDrive() {
        val counter = MountainClimberRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val output = counter.process(partialDriveMetrics(), timestampMillis = 500)

        assertFalse(output.completedRep)
        assertEquals(0, output.repCount)
    }

    @Test
    fun losingVisibilityClearsActiveDrive() {
        val counter = MountainClimberRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        counter.process(leftDriveMetrics(), timestampMillis = 400)
        counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 700)
        val output = counter.process(leftDriveMetrics(), timestampMillis = 1_100)

        assertFalse(output.completedRep)
        assertEquals(1, output.repCount)
        assertEquals(TrackingCue.StartInPlank, output.cue)
    }

    @Test
    fun debouncesFastSideChanges() {
        val counter = MountainClimberRepCounter(targetReps = 12)

        counter.process(plankMetrics(), timestampMillis = 0)
        val first = counter.process(leftDriveMetrics(), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 500)
        val jitter = counter.process(rightDriveMetrics(), timestampMillis = 600)

        assertTrue(first.completedRep)
        assertFalse(jitter.completedRep)
        assertEquals(1, jitter.repCount)
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        val counter = MountainClimberRepCounter(targetReps = 2)

        counter.process(plankMetrics(), timestampMillis = 0)
        counter.process(leftDriveMetrics(), timestampMillis = 400)
        counter.process(plankMetrics(), timestampMillis = 900)
        val output = counter.process(rightDriveMetrics(), timestampMillis = 1_400)

        assertTrue(output.completedRep)
        assertEquals(2, output.repCount)
        assertEquals(TrackingCue.SetComplete, output.cue)
    }

    private fun plankMetrics(): PoseMetrics = metrics(leftKneeToShoulderRatio = 1.05f, rightKneeToShoulderRatio = 1.05f)

    private fun partialDriveMetrics(): PoseMetrics = metrics(leftKneeToShoulderRatio = 0.52f, rightKneeToShoulderRatio = 1.05f)

    private fun leftDriveMetrics(): PoseMetrics = metrics(leftKneeToShoulderRatio = 0.25f, rightKneeToShoulderRatio = 1.05f)

    private fun rightDriveMetrics(): PoseMetrics = metrics(leftKneeToShoulderRatio = 1.05f, rightKneeToShoulderRatio = 0.25f)

    private fun metrics(
        leftKneeToShoulderRatio: Float,
        rightKneeToShoulderRatio: Float,
    ): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            bodyLineDeviationRatio = 0.08f,
            leftKneeToShoulderRatio = leftKneeToShoulderRatio,
            rightKneeToShoulderRatio = rightKneeToShoulderRatio,
        )
    }
}
