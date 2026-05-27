package com.repcount.app.domain.tracking

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot

private const val DEFAULT_FRAME_MARGIN_RATIO = 0.08f

data class PosePoint(
    val x: Float,
    val y: Float,
    val confidence: Float,
)

data class BodyPose(
    val imageWidth: Int,
    val imageHeight: Int,
    val leftShoulder: PosePoint?,
    val rightShoulder: PosePoint?,
    val leftHip: PosePoint?,
    val rightHip: PosePoint?,
    val leftKnee: PosePoint?,
    val rightKnee: PosePoint?,
    val leftAnkle: PosePoint?,
    val rightAnkle: PosePoint?,
    val leftElbow: PosePoint? = null,
    val rightElbow: PosePoint? = null,
    val leftWrist: PosePoint? = null,
    val rightWrist: PosePoint? = null,
    val usesPreviewCoordinates: Boolean = false,
) {
    val points: List<PosePoint> = listOfNotNull(
        leftShoulder,
        rightShoulder,
        leftElbow,
        rightElbow,
        leftWrist,
        rightWrist,
        leftHip,
        rightHip,
        leftKnee,
        rightKnee,
        leftAnkle,
        rightAnkle,
    )

    fun toMetrics(
        minConfidence: Float = 0.35f,
        frameMarginRatio: Float = DEFAULT_FRAME_MARGIN_RATIO,
    ): PoseMetrics {
        fun invisibleMetrics(): PoseMetrics {
            return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        }

        fun PosePoint?.trackable(): PosePoint? {
            return this?.takeIf {
                it.confidence >= minConfidence &&
                    it.isInsideFrame(imageWidth, imageHeight, frameMarginRatio)
            }
        }

        val leftShoulderPoint = leftShoulder.trackable()
        val rightShoulderPoint = rightShoulder.trackable()
        val leftHipPoint = leftHip.trackable()
        val rightHipPoint = rightHip.trackable()
        val leftKneePoint = leftKnee.trackable()
        val rightKneePoint = rightKnee.trackable()
        val leftAnklePoint = leftAnkle.trackable()
        val rightAnklePoint = rightAnkle.trackable()
        val leftElbowPoint = leftElbow.trackable()
        val rightElbowPoint = rightElbow.trackable()
        val leftWristPoint = leftWrist.trackable()
        val rightWristPoint = rightWrist.trackable()

        val shoulderCenter = midpointOrSingle(leftShoulderPoint, rightShoulderPoint)
        val hipCenter = midpointOrSingle(leftHipPoint, rightHipPoint)
        val kneeCenter = midpointOrSingle(leftKneePoint, rightKneePoint)
        val ankleCenter = midpointOrSingle(leftAnklePoint, rightAnklePoint)

        val hasCompleteLeftSide = leftShoulderPoint != null &&
            leftHipPoint != null &&
            leftKneePoint != null &&
            leftAnklePoint != null
        val hasCompleteRightSide = rightShoulderPoint != null &&
            rightHipPoint != null &&
            rightKneePoint != null &&
            rightAnklePoint != null
        val hasCenteredBody = shoulderCenter != null &&
            hipCenter != null &&
            kneeCenter != null &&
            ankleCenter != null &&
            listOfNotNull(
                leftShoulderPoint,
                rightShoulderPoint,
                leftHipPoint,
                rightHipPoint,
                leftKneePoint,
                rightKneePoint,
                leftAnklePoint,
                rightAnklePoint,
            ).size >= 6
        if (!hasCompleteLeftSide && !hasCompleteRightSide && !hasCenteredBody) {
            return invisibleMetrics()
        }
        val visibleShoulderCenter = shoulderCenter ?: return invisibleMetrics()
        val visibleHipCenter = hipCenter ?: return invisibleMetrics()
        val visibleKneeCenter = kneeCenter ?: return invisibleMetrics()
        val visibleAnkleCenter = ankleCenter ?: return invisibleMetrics()

        val kneeAngles = listOfNotNull(
            jointAngle(leftHipPoint, leftKneePoint, leftAnklePoint),
            jointAngle(rightHipPoint, rightKneePoint, rightAnklePoint),
        )
        val bodyHeight = abs(visibleAnkleCenter.y - visibleShoulderCenter.y).coerceAtLeast(1f)
        val bodyLength = hypot(
            visibleAnkleCenter.x - visibleShoulderCenter.x,
            visibleAnkleCenter.y - visibleShoulderCenter.y,
        ).coerceAtLeast(1f)
        val shoulderWidth = distanceOrNull(leftShoulderPoint, rightShoulderPoint)?.coerceAtLeast(1f)
        val kneeToAnkle = abs(visibleAnkleCenter.y - visibleKneeCenter.y).coerceAtLeast(1f)
        val hipToKneeRatio = (visibleKneeCenter.y - visibleHipCenter.y) / kneeToAnkle
        val elbowAngles = listOfNotNull(
            jointAngle(leftShoulderPoint, leftElbowPoint, leftWristPoint),
            jointAngle(rightShoulderPoint, rightElbowPoint, rightWristPoint),
        )
        val confidence = listOfNotNull(
            leftShoulderPoint,
            rightShoulderPoint,
            leftHipPoint,
            rightHipPoint,
            leftKneePoint,
            rightKneePoint,
            leftAnklePoint,
            rightAnklePoint,
        )
            .map { it.confidence }
            .average()
            .toFloat()
        return PoseMetrics(
            averageKneeAngle = kneeAngles.averageOrNull(),
            visible = true,
            confidence = confidence,
            hipCenterY = visibleHipCenter.y,
            kneeCenterY = visibleKneeCenter.y,
            ankleCenterY = visibleAnkleCenter.y,
            shoulderCenterY = visibleShoulderCenter.y,
            bodyHeight = bodyHeight,
            bodyLength = bodyLength,
            hipToKneeRatio = hipToKneeRatio,
            averageElbowAngle = elbowAngles.averageOrNull(),
            bodyLineDeviationRatio = pointLineDistance(
                visibleHipCenter,
                visibleShoulderCenter,
                visibleAnkleCenter,
            ) / bodyLength,
            leftWristToRightShoulderRatio = normalizedPointDistance(
                point = leftWristPoint,
                target = rightShoulderPoint,
                denominator = shoulderWidth,
            ),
            rightWristToLeftShoulderRatio = normalizedPointDistance(
                point = rightWristPoint,
                target = leftShoulderPoint,
                denominator = shoulderWidth,
            ),
        )
    }
}

data class PoseMetrics(
    val averageKneeAngle: Float?,
    val visible: Boolean,
    val confidence: Float,
    val hipCenterY: Float? = null,
    val kneeCenterY: Float? = null,
    val ankleCenterY: Float? = null,
    val shoulderCenterY: Float? = null,
    val bodyHeight: Float? = null,
    val bodyLength: Float? = null,
    val hipToKneeRatio: Float? = null,
    val averageElbowAngle: Float? = null,
    val bodyLineDeviationRatio: Float? = null,
    val leftWristToRightShoulderRatio: Float? = null,
    val rightWristToLeftShoulderRatio: Float? = null,
)

private fun midpoint(a: PosePoint, b: PosePoint): PosePoint {
    return PosePoint(
        x = (a.x + b.x) / 2f,
        y = (a.y + b.y) / 2f,
        confidence = minOf(a.confidence, b.confidence),
    )
}

private fun midpointOrSingle(a: PosePoint?, b: PosePoint?): PosePoint? {
    return when {
        a != null && b != null -> midpoint(a, b)
        a != null -> a
        else -> b
    }
}

private fun PosePoint.isInsideFrame(imageWidth: Int, imageHeight: Int, marginRatio: Float): Boolean {
    val safeMarginRatio = marginRatio.coerceAtLeast(0f)
    val horizontalMargin = imageWidth * safeMarginRatio
    val verticalMargin = imageHeight * safeMarginRatio
    return x in -horizontalMargin..(imageWidth + horizontalMargin) &&
        y in -verticalMargin..(imageHeight + verticalMargin)
}

private fun angle(a: PosePoint, b: PosePoint, c: PosePoint): Float {
    val abX = a.x - b.x
    val abY = a.y - b.y
    val cbX = c.x - b.x
    val cbY = c.y - b.y
    val dot = abX * cbX + abY * cbY
    val magnitude = hypot(abX, abY) * hypot(cbX, cbY)
    if (magnitude == 0f) return 0f
    return Math.toDegrees(acos((dot / magnitude).coerceIn(-1f, 1f)).toDouble()).toFloat()
}

private fun distance(a: PosePoint, b: PosePoint): Float {
    return hypot(a.x - b.x, a.y - b.y)
}

private fun distanceOrNull(a: PosePoint?, b: PosePoint?): Float? {
    if (a == null || b == null) return null
    return distance(a, b)
}

private fun jointAngle(
    a: PosePoint?,
    b: PosePoint?,
    c: PosePoint?,
): Float? {
    if (a == null || b == null || c == null) return null
    return angle(a, b, c)
}

private fun pointLineDistance(point: PosePoint, lineStart: PosePoint, lineEnd: PosePoint): Float {
    val lineX = lineEnd.x - lineStart.x
    val lineY = lineEnd.y - lineStart.y
    val numerator = abs(lineY * point.x - lineX * point.y + lineEnd.x * lineStart.y - lineEnd.y * lineStart.x)
    val denominator = hypot(lineX, lineY)
    return if (denominator == 0f) 0f else numerator / denominator
}

private fun normalizedPointDistance(
    point: PosePoint?,
    target: PosePoint?,
    denominator: Float?,
): Float? {
    if (point == null || target == null || denominator == null) return null
    return distance(point, target) / denominator.coerceAtLeast(1f)
}

private fun List<Float>.averageOrNull(): Float? {
    return if (isEmpty()) null else average().toFloat()
}
