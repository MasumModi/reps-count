package com.repcount.app.ui.tracking

import android.view.Surface
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.TransformExperimental
import androidx.camera.view.PreviewView
import androidx.camera.view.transform.CoordinateTransform
import androidx.camera.view.transform.ImageProxyTransformFactory
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.repcount.app.domain.tracking.BodyPose
import com.repcount.app.data.tracking.PoseAnalyzer
import com.repcount.app.data.tracking.PoseModelState
import com.repcount.app.domain.tracking.PosePoint
import com.repcount.app.ui.design.RepColors
import java.util.concurrent.Executors
import kotlin.math.max

@Composable
fun CameraPoseView(
    modifier: Modifier = Modifier,
    onPose: (BodyPose) -> Unit,
    onError: (Throwable) -> Unit,
    onBindError: (Throwable) -> Unit = onError,
    onLensChanged: (TrackingCameraLens) -> Unit = {},
    onPoseModelStateChanged: (PoseModelState) -> Unit = {},
    retryToken: Int = 0,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnPose by rememberUpdatedState(onPose)
    val currentOnError by rememberUpdatedState(onError)
    val currentOnBindError by rememberUpdatedState(onBindError)
    val currentOnLensChanged by rememberUpdatedState(onLensChanged)
    val currentOnPoseModelStateChanged by rememberUpdatedState(onPoseModelStateChanged)
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            keepScreenOn = true
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val analyzer = remember(previewView, mainExecutor, retryToken) {
        PoseAnalyzer(
            onPose = { currentOnPose(it) },
            onError = { currentOnError(it) },
            onModelStateChanged = { currentOnPoseModelStateChanged(it) },
            resultExecutor = mainExecutor,
            transformPose = { imageProxy, bodyPose ->
                bodyPose.toPreviewCoordinates(imageProxy, previewView)
            },
        )
    }

    AndroidView(factory = { previewView }, modifier = modifier)

    DisposableEffect(lifecycleOwner, previewView, analyzer, retryToken) {
        val cameraExecutor = Executors.newSingleThreadExecutor()
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var disposed = false
        fun bindCamera(cameraProvider: ProcessCameraProvider) {
            if (disposed) return
            if (previewView.width == 0 || previewView.height == 0) {
                previewView.post { bindCamera(cameraProvider) }
                return
            }

            val targetRotation = previewView.display?.rotation ?: Surface.ROTATION_0
            val resolutionSelector = ResolutionSelector.Builder()
                .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
                .build()
            val preview = Preview.Builder()
                .setResolutionSelector(resolutionSelector)
                .setTargetRotation(targetRotation)
                .build()
                .also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val analysis = ImageAnalysis.Builder()
                .setResolutionSelector(resolutionSelector)
                .setTargetRotation(targetRotation)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { it.setAnalyzer(cameraExecutor, analyzer) }
            val selectedLens = cameraProvider.selectTrackingCameraLens()
            if (selectedLens == null) {
                currentOnBindError(NoTrackingCameraException())
                return
            }
            currentOnLensChanged(selectedLens)
            val useCaseGroup = previewView.getViewPort(targetRotation)?.let { viewPort ->
                UseCaseGroup.Builder()
                    .setViewPort(viewPort)
                    .addUseCase(preview)
                    .addUseCase(analysis)
                    .build()
            }

            runCatching {
                cameraProvider.unbindAll()
                if (useCaseGroup != null) {
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selectedLens.cameraSelector,
                        useCaseGroup,
                    )
                } else {
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selectedLens.cameraSelector,
                        preview,
                        analysis,
                    )
                }
            }.onFailure { error ->
                currentOnBindError(error)
            }
        }
        val listener = Runnable {
            runCatching { providerFuture.get() }
                .onSuccess(::bindCamera)
                .onFailure { error -> currentOnBindError(error) }
        }
        providerFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            previewView.keepScreenOn = false
            analyzer.close()
            cameraExecutor.shutdown()
            runCatching { providerFuture.get().unbindAll() }
        }
    }
}

enum class TrackingCameraLens(
    val cameraSelector: CameraSelector,
    val mirrorsPreview: Boolean,
) {
    Front(CameraSelector.DEFAULT_FRONT_CAMERA, mirrorsPreview = true),
    Back(CameraSelector.DEFAULT_BACK_CAMERA, mirrorsPreview = false),
}

data class TrackingCameraAvailability(
    val hasFrontCamera: Boolean,
    val hasBackCamera: Boolean,
)

class NoTrackingCameraException : IllegalStateException("No front or back camera is available for tracking.")

internal fun selectTrackingCameraLens(availability: TrackingCameraAvailability): TrackingCameraLens? {
    return when {
        availability.hasFrontCamera -> TrackingCameraLens.Front
        availability.hasBackCamera -> TrackingCameraLens.Back
        else -> null
    }
}

private fun ProcessCameraProvider.selectTrackingCameraLens(): TrackingCameraLens? {
    return selectTrackingCameraLens(
        TrackingCameraAvailability(
            hasFrontCamera = hasCameraSafely(CameraSelector.DEFAULT_FRONT_CAMERA),
            hasBackCamera = hasCameraSafely(CameraSelector.DEFAULT_BACK_CAMERA),
        ),
    )
}

private fun ProcessCameraProvider.hasCameraSafely(selector: CameraSelector): Boolean {
    return runCatching { hasCamera(selector) }.getOrDefault(false)
}

@Composable
fun PoseSkeletonOverlay(
    pose: BodyPose?,
    modifier: Modifier = Modifier,
    mirrorFrontCamera: Boolean = true,
) {
    if (pose == null) return
    Canvas(modifier = modifier) {
        fun map(point: PosePoint): Offset {
            if (pose.usesPreviewCoordinates) {
                return Offset(point.x, point.y)
            }
            val imageWidth = pose.imageWidth.coerceAtLeast(1).toFloat()
            val imageHeight = pose.imageHeight.coerceAtLeast(1).toFloat()
            val scale = max(size.width / imageWidth, size.height / imageHeight)
            val drawnWidth = imageWidth * scale
            val drawnHeight = imageHeight * scale
            val offsetX = (size.width - drawnWidth) / 2f
            val offsetY = (size.height - drawnHeight) / 2f
            val rawX = point.x * scale + offsetX
            val x = if (mirrorFrontCamera) size.width - rawX else rawX
            val y = point.y * scale + offsetY
            return Offset(x, y)
        }

        val pairs = listOf(
            pose.leftShoulder to pose.rightShoulder,
            pose.leftShoulder to pose.leftElbow,
            pose.leftElbow to pose.leftWrist,
            pose.rightShoulder to pose.rightElbow,
            pose.rightElbow to pose.rightWrist,
            pose.leftShoulder to pose.leftHip,
            pose.rightShoulder to pose.rightHip,
            pose.leftHip to pose.rightHip,
            pose.leftHip to pose.leftKnee,
            pose.rightHip to pose.rightKnee,
            pose.leftKnee to pose.leftAnkle,
            pose.rightKnee to pose.rightAnkle,
        )
        pairs.forEach { (a, b) ->
            if (a != null && b != null && a.confidence >= 0.42f && b.confidence >= 0.42f) {
                drawLine(
                    color = RepColors.Cyan.copy(alpha = 0.88f),
                    start = map(a),
                    end = map(b),
                    strokeWidth = 7.5f,
                    cap = StrokeCap.Round,
                )
            }
        }
        pose.points.filter { it.confidence >= 0.42f }.forEach { point ->
            drawCircle(RepColors.Volt, radius = 10f, center = map(point))
        }
    }
}

@OptIn(TransformExperimental::class)
private fun BodyPose.toPreviewCoordinates(imageProxy: ImageProxy, previewView: PreviewView): BodyPose {
    val targetTransform = previewView.outputTransform ?: return this
    val sourceTransform = ImageProxyTransformFactory()
        .apply {
            setUsingCropRect(false)
            setUsingRotationDegrees(true)
        }
        .getOutputTransform(imageProxy)
    val coordinateTransform = CoordinateTransform(sourceTransform, targetTransform)

    fun map(point: PosePoint?): PosePoint? {
        point ?: return null
        val coordinates = floatArrayOf(point.x, point.y)
        coordinateTransform.mapPoints(coordinates)
        return point.copy(x = coordinates[0], y = coordinates[1])
    }

    return copy(
        imageWidth = previewView.width,
        imageHeight = previewView.height,
        leftShoulder = map(leftShoulder),
        rightShoulder = map(rightShoulder),
        leftHip = map(leftHip),
        rightHip = map(rightHip),
        leftKnee = map(leftKnee),
        rightKnee = map(rightKnee),
        leftAnkle = map(leftAnkle),
        rightAnkle = map(rightAnkle),
        leftElbow = map(leftElbow),
        rightElbow = map(rightElbow),
        leftWrist = map(leftWrist),
        rightWrist = map(rightWrist),
        usesPreviewCoordinates = true,
    )
}
