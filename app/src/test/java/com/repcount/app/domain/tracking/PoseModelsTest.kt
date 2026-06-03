package com.repcount.app.domain.tracking

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PoseModelsTest {
    @Test
    fun visibleMetricsRequireTrackableBodyLine() {
        val pose = fullBodyPose(leftShoulder = null, rightShoulder = null)

        val metrics = pose.toMetrics()

        assertFalse(metrics.visible)
    }

    @Test
    fun visibleMetricsAcceptCriticalLandmarksInsideFrameMargin() {
        val pose = fullBodyPose(rightAnkle = point(560f, 1_040f))

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
    }

    @Test
    fun visibleMetricsRejectCriticalLandmarksOutsideFrameMargin() {
        val pose = fullBodyPose(
            leftAnkle = point(455f, 1_120f),
            rightAnkle = point(560f, 1_120f),
        )

        val metrics = pose.toMetrics()

        assertFalse(metrics.visible)
    }

    @Test
    fun visibleMetricsAcceptOneCompleteBodySide() {
        val pose = fullBodyPose(
            leftShoulder = null,
            leftHip = null,
            leftKnee = null,
            leftAnkle = null,
        )

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertEquals(180f, metrics.averageKneeAngle ?: 0f, 0.01f)
    }

    @Test
    fun visibleMetricsAcceptFullBodyInsideFrame() {
        val pose = fullBodyPose()

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertEquals(830f, metrics.bodyLength ?: 0f, 0.01f)
    }

    @Test
    fun visibleMetricsIncludeElbowAngleWhenArmsAreInFrame() {
        val pose = fullBodyPose(
            leftShoulder = point(400f, 100f),
            leftElbow = point(400f, 200f),
            leftWrist = point(400f, 300f),
            rightShoulder = point(600f, 100f),
            rightElbow = point(600f, 200f),
            rightWrist = point(600f, 300f),
        )

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertEquals(180f, metrics.averageElbowAngle ?: 0f, 0.01f)
    }

    @Test
    fun visibleMetricsIncludeSideSpecificJointAngles() {
        val pose = fullBodyPose(
            leftShoulder = point(400f, 100f),
            leftElbow = point(400f, 200f),
            leftWrist = point(400f, 300f),
            rightShoulder = point(600f, 100f),
            rightElbow = point(600f, 200f),
            rightWrist = point(600f, 300f),
        )

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertEquals(180f, metrics.leftKneeAngle ?: 0f, 0.01f)
        assertEquals(180f, metrics.rightKneeAngle ?: 0f, 0.01f)
        assertEquals(180f, metrics.leftElbowAngle ?: 0f, 0.01f)
        assertEquals(180f, metrics.rightElbowAngle ?: 0f, 0.01f)
    }

    @Test
    fun visibleMetricsIncludeElbowAngleWhenArmIsInsideFrameMargin() {
        val pose = fullBodyPose(
            leftShoulder = point(400f, 100f),
            leftElbow = point(400f, -20f),
            leftWrist = point(400f, -60f),
        )

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertEquals(180f, metrics.averageElbowAngle ?: 0f, 0.01f)
    }

    @Test
    fun visibleMetricsIgnoreElbowAngleWhenArmIsOutsideFrameMargin() {
        val pose = fullBodyPose(
            leftShoulder = point(400f, 100f),
            leftElbow = point(400f, -20f),
            leftWrist = point(400f, -120f),
        )

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertNull(metrics.averageElbowAngle)
    }

    @Test
    fun upperBodyMetricsIncludeBicepCurlSignalsWithoutFullBodyVisibility() {
        val pose = fullBodyPose(
            leftHip = null,
            rightHip = null,
            leftKnee = null,
            rightKnee = null,
            leftAnkle = null,
            rightAnkle = null,
            leftShoulder = point(400f, 100f),
            leftElbow = point(400f, 200f),
            leftWrist = point(400f, 300f),
        )

        val metrics = pose.toMetrics()

        assertFalse(metrics.visible)
        assertEquals(180f, metrics.leftElbowAngle ?: 0f, 0.01f)
        assertEquals(-1f, metrics.leftWristAboveElbowRatio ?: 0f, 0.01f)
        assertEquals(0.9f, metrics.confidence, 0.01f)
    }

    @Test
    fun visibleMetricsIncludeOppositeShoulderTapDistancesWhenWristsAreInFrame() {
        val pose = fullBodyPose(
            leftShoulder = point(400f, 120f),
            rightShoulder = point(600f, 120f),
            leftWrist = point(600f, 120f),
            rightWrist = point(400f, 120f),
        )

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertEquals(0f, metrics.leftWristToRightShoulderRatio ?: -1f, 0.01f)
        assertEquals(0f, metrics.rightWristToLeftShoulderRatio ?: -1f, 0.01f)
    }

    @Test
    fun visibleMetricsIncludeHandsOverShouldersRatioForPullUps() {
        val pose = fullBodyPose(
            leftShoulder = point(400f, 220f),
            rightShoulder = point(600f, 220f),
            leftWrist = point(400f, 120f),
            rightWrist = point(600f, 120f),
        )

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertTrue((metrics.handsOverShouldersRatio ?: 0f) > 0f)
    }

    @Test
    fun visibleMetricsIncludeKneeToShoulderRatiosForMountainClimbers() {
        val pose = fullBodyPose(
            leftShoulder = point(400f, 120f),
            rightShoulder = point(600f, 120f),
            leftKnee = point(400f, 120f),
            rightKnee = point(600f, 120f),
        )

        val metrics = pose.toMetrics()

        assertTrue(metrics.visible)
        assertEquals(0f, metrics.leftKneeToShoulderRatio ?: -1f, 0.01f)
        assertEquals(0f, metrics.rightKneeToShoulderRatio ?: -1f, 0.01f)
    }

    private fun fullBodyPose(
        leftShoulder: PosePoint? = point(440f, 120f),
        rightShoulder: PosePoint? = point(560f, 120f),
        leftHip: PosePoint? = point(455f, 430f),
        rightHip: PosePoint? = point(545f, 430f),
        leftKnee: PosePoint? = point(455f, 680f),
        rightKnee: PosePoint? = point(545f, 680f),
        leftAnkle: PosePoint? = point(455f, 950f),
        rightAnkle: PosePoint? = point(545f, 950f),
        leftElbow: PosePoint? = null,
        rightElbow: PosePoint? = null,
        leftWrist: PosePoint? = null,
        rightWrist: PosePoint? = null,
    ): BodyPose {
        return BodyPose(
            imageWidth = 1_000,
            imageHeight = 1_000,
            leftShoulder = leftShoulder,
            rightShoulder = rightShoulder,
            leftHip = leftHip,
            rightHip = rightHip,
            leftKnee = leftKnee,
            rightKnee = rightKnee,
            leftAnkle = leftAnkle,
            rightAnkle = rightAnkle,
            leftElbow = leftElbow,
            rightElbow = rightElbow,
            leftWrist = leftWrist,
            rightWrist = rightWrist,
        )
    }

    private fun point(x: Float, y: Float): PosePoint {
        return PosePoint(x = x, y = y, confidence = 0.9f)
    }
}
