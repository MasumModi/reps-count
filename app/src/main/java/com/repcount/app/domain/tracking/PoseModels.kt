package com.repcount.app.domain.tracking

import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.hypot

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

    fun toMetrics(minConfidence: Float = 0.35f): PoseMetrics {
        val criticalPoints = listOfNotNull(
            leftShoulder,
            rightShoulder,
            leftHip,
            rightHip,
            leftKnee,
            rightKnee,
            leftAnkle,
            rightAnkle,
        )
        if (
            criticalPoints.size < 8 ||
            criticalPoints.any { it.confidence < minConfidence } ||
            criticalPoints.any { !it.isInsideFrame(imageWidth, imageHeight) }
        ) {
            return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        }

        val leftShoulderPoint = leftShoulder ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val rightShoulderPoint = rightShoulder ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val leftHipPoint = leftHip ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val rightHipPoint = rightHip ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val leftKneePoint = leftKnee ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val rightKneePoint = rightKnee ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val leftAnklePoint = leftAnkle ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)
        val rightAnklePoint = rightAnkle ?: return PoseMetrics(averageKneeAngle = null, visible = false, confidence = 0f)

        val leftAngle = angle(leftHipPoint, leftKneePoint, leftAnklePoint)
        val rightAngle = angle(rightHipPoint, rightKneePoint, rightAnklePoint)
        val hipCenter = midpoint(leftHipPoint, rightHipPoint)
        val kneeCenter = midpoint(leftKneePoint, rightKneePoint)
        val ankleCenter = midpoint(leftAnklePoint, rightAnklePoint)
        val shoulderCenter = midpoint(leftShoulderPoint, rightShoulderPoint)
        val bodyHeight = abs(ankleCenter.y - shoulderCenter.y).coerceAtLeast(1f)
        val bodyLength = hypot(ankleCenter.x - shoulderCenter.x, ankleCenter.y - shoulderCenter.y).coerceAtLeast(1f)
        val shoulderWidth = distance(leftShoulderPoint, rightShoulderPoint).coerceAtLeast(1f)
        val kneeToAnkle = abs(ankleCenter.y - kneeCenter.y).coerceAtLeast(1f)
        val hipToKneeRatio = (kneeCenter.y - hipCenter.y) / kneeToAnkle
        val elbowAngles = listOfNotNull(
            jointAngle(leftShoulder, leftElbow, leftWrist, minConfidence, imageWidth, imageHeight),
            jointAngle(rightShoulder, rightElbow, rightWrist, minConfidence, imageWidth, imageHeight),
        )
        val confidence = criticalPoints
            .map { it.confidence }
            .average()
            .toFloat()
        return PoseMetrics(
            averageKneeAngle = (leftAngle + rightAngle) / 2f,
            visible = true,
            confidence = confidence,
            hipCenterY = hipCenter.y,
            kneeCenterY = kneeCenter.y,
            ankleCenterY = ankleCenter.y,
            shoulderCenterY = shoulderCenter.y,
            bodyHeight = bodyHeight,
            bodyLength = bodyLength,
            hipToKneeRatio = hipToKneeRatio,
            averageElbowAngle = elbowAngles.averageOrNull(),
            bodyLineDeviationRatio = pointLineDistance(hipCenter, shoulderCenter, ankleCenter) / bodyLength,
            leftWristToRightShoulderRatio = normalizedPointDistance(
                point = leftWrist,
                target = rightShoulderPoint,
                denominator = shoulderWidth,
                minConfidence = minConfidence,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
            ),
            rightWristToLeftShoulderRatio = normalizedPointDistance(
                point = rightWrist,
                target = leftShoulderPoint,
                denominator = shoulderWidth,
                minConfidence = minConfidence,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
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

private fun PosePoint.isInsideFrame(imageWidth: Int, imageHeight: Int): Boolean {
    return x in 0f..imageWidth.toFloat() && y in 0f..imageHeight.toFloat()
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

private fun jointAngle(
    a: PosePoint?,
    b: PosePoint?,
    c: PosePoint?,
    minConfidence: Float,
    imageWidth: Int,
    imageHeight: Int,
): Float? {
    if (a == null || b == null || c == null) return null
    val points = listOf(a, b, c)
    if (points.any { it.confidence < minConfidence } || points.any { !it.isInsideFrame(imageWidth, imageHeight) }) {
        return null
    }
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
    target: PosePoint,
    denominator: Float,
    minConfidence: Float,
    imageWidth: Int,
    imageHeight: Int,
): Float? {
    if (point == null || point.confidence < minConfidence || !point.isInsideFrame(imageWidth, imageHeight)) {
        return null
    }
    return distance(point, target) / denominator.coerceAtLeast(1f)
}

private fun List<Float>.averageOrNull(): Float? {
    return if (isEmpty()) null else average().toFloat()
}
