package com.repcount.app.ui.tracking

import android.view.Surface
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.repcount.app.tracking.BodyPose
import com.repcount.app.tracking.PoseAnalyzer
import com.repcount.app.tracking.PosePoint
import com.repcount.app.ui.design.RepColors
import java.util.concurrent.Executors
import kotlin.math.max

@Composable
fun CameraPoseView(
    modifier: Modifier = Modifier,
    onPose: (BodyPose) -> Unit,
    onError: (Throwable) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val analyzer = remember { PoseAnalyzer(onPose = onPose, onError = onError) }

    AndroidView(factory = { previewView }, modifier = modifier)

    DisposableEffect(lifecycleOwner, previewView, analyzer) {
        val cameraExecutor = Executors.newSingleThreadExecutor()
        val providerFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            val cameraProvider = providerFuture.get()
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

            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_FRONT_CAMERA,
                preview,
                analysis,
            )
        }
        providerFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose {
            analyzer.close()
            cameraExecutor.shutdown()
            runCatching { providerFuture.get().unbindAll() }
        }
    }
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
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round,
                )
            }
        }
        pose.points.filter { it.confidence >= 0.42f }.forEach { point ->
            drawCircle(RepColors.Volt, radius = 8f, center = map(point))
        }
    }
}
