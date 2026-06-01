package com.repcount.app.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PushUpVariantRepCounterTest {
    @Test
    fun countsRepAfterBottomAndReturnToLockedOutTop() {
        pushUpVariantCounters(targetReps = 12).forEach { scenario ->
            val counter = scenario.create()

            counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
            counter.process(metrics(elbowAngle = 92f), timestampMillis = 500)
            val output = counter.process(metrics(elbowAngle = 166f), timestampMillis = 1_100)

            assertTrue("${scenario.name} should count a full rep", output.completedRep)
            assertEquals(1, output.repCount)
            assertEquals(TrackingCue.GoodRep, output.cue)
        }
    }

    @Test
    fun doesNotCountPartialRepWithoutElbowDepth() {
        pushUpVariantCounters(targetReps = 12).forEach { scenario ->
            val counter = scenario.create()

            counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
            counter.process(metrics(elbowAngle = 132f), timestampMillis = 300)
            val output = counter.process(metrics(elbowAngle = 166f), timestampMillis = 900)

            assertFalse("${scenario.name} should reject partial depth", output.completedRep)
            assertEquals(0, output.repCount)
        }
    }

    @Test
    fun losingVisibilityClearsPartialDepth() {
        pushUpVariantCounters(targetReps = 12).forEach { scenario ->
            val counter = scenario.create()

            counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
            counter.process(metrics(elbowAngle = 92f), timestampMillis = 300)
            counter.process(PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f), timestampMillis = 600)
            val output = counter.process(metrics(elbowAngle = 166f), timestampMillis = 1_100)

            assertFalse("${scenario.name} should clear depth when body is lost", output.completedRep)
            assertEquals(0, output.repCount)
        }
    }

    @Test
    fun debouncesFastJitterAfterCompletedRep() {
        pushUpVariantCounters(targetReps = 12).forEach { scenario ->
            val counter = scenario.create()

            counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
            counter.process(metrics(elbowAngle = 92f), timestampMillis = 300)
            val first = counter.process(metrics(elbowAngle = 166f), timestampMillis = 900)
            counter.process(metrics(elbowAngle = 92f), timestampMillis = 1_000)
            val jitter = counter.process(metrics(elbowAngle = 166f), timestampMillis = 1_200)

            assertTrue("${scenario.name} should count the first rep", first.completedRep)
            assertFalse("${scenario.name} should debounce jitter", jitter.completedRep)
            assertEquals(1, jitter.repCount)
        }
    }

    @Test
    fun reportsSetCompleteAtTargetReps() {
        pushUpVariantCounters(targetReps = 2).forEach { scenario ->
            val counter = scenario.create()

            counter.process(metrics(elbowAngle = 170f), timestampMillis = 0)
            counter.process(metrics(elbowAngle = 92f), timestampMillis = 300)
            counter.process(metrics(elbowAngle = 166f), timestampMillis = 900)
            counter.process(metrics(elbowAngle = 92f), timestampMillis = 1_500)
            val output = counter.process(metrics(elbowAngle = 166f), timestampMillis = 2_200)

            assertTrue("${scenario.name} should count the second rep", output.completedRep)
            assertEquals(2, output.repCount)
            assertEquals(TrackingCue.SetComplete, output.cue)
        }
    }

    private fun pushUpVariantCounters(targetReps: Int): List<CounterScenario> {
        return listOf(
            CounterScenario("knee push-ups") { KneePushUpRepCounter(targetReps) },
            CounterScenario("incline push-ups") { InclinePushUpRepCounter(targetReps) },
            CounterScenario("wide push-ups") { WidePushUpRepCounter(targetReps) },
            CounterScenario("diamond push-ups") { DiamondPushUpRepCounter(targetReps) },
            CounterScenario("pike push-ups") { PikePushUpRepCounter(targetReps) },
        )
    }

    private fun metrics(elbowAngle: Float): PoseMetrics {
        return PoseMetrics(
            averageKneeAngle = null,
            visible = true,
            confidence = 0.9f,
            averageElbowAngle = elbowAngle,
            bodyLineDeviationRatio = 0.05f,
        )
    }

    private data class CounterScenario(
        val name: String,
        val create: () -> ExerciseRepCounter,
    )
}
