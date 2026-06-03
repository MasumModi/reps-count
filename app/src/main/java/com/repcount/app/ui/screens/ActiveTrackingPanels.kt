package com.repcount.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.repcount.app.R
import com.repcount.app.data.tracking.PoseModelState
import com.repcount.app.domain.tracking.BodyPose
import com.repcount.app.domain.tracking.PoseMetrics
import com.repcount.app.domain.tracking.TrackingCue
import com.repcount.app.domain.workout.WorkoutExercise
import com.repcount.app.ui.components.CameraIcon
import com.repcount.app.ui.components.HudPanel
import com.repcount.app.ui.components.IconTileButton
import com.repcount.app.ui.components.Label
import com.repcount.app.ui.components.PauseIcon
import com.repcount.app.ui.components.PlayIcon
import com.repcount.app.ui.components.PrimaryActionButton
import com.repcount.app.ui.components.SettingsIcon
import com.repcount.app.ui.components.StatusPill
import com.repcount.app.ui.components.StopIcon
import com.repcount.app.ui.design.RepColors
import com.repcount.app.ui.design.RepDimens
import com.repcount.app.ui.design.RepSpacing
import com.repcount.app.ui.exerciseLabel
import com.repcount.app.ui.tracking.CameraPoseView
import com.repcount.app.ui.tracking.PoseSkeletonOverlay
import com.repcount.app.ui.tracking.TrackingCameraLens
import java.util.Locale

@Composable
internal fun ActiveTrackingCameraLayer(
    hasCameraPermission: Boolean,
    pose: BodyPose?,
    onPose: (BodyPose) -> Unit,
    onError: (Throwable) -> Unit,
    onBindError: (Throwable) -> Unit,
    onLensChanged: (TrackingCameraLens) -> Unit,
    onPoseModelStateChanged: (PoseModelState) -> Unit,
    cameraFailure: String?,
    canRetryCamera: Boolean,
    poseModelState: PoseModelState,
    poseModelFailure: String?,
    retryToken: Int,
    onRetryCamera: () -> Unit,
    onRetryPoseModel: () -> Unit,
    cameraPermissionStatus: CameraPermissionStatus,
    onRequestPermission: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
) {
    var activeLens by remember { mutableStateOf<TrackingCameraLens?>(null) }
    if (cameraFailure != null) {
        CameraFailureGate(
            message = cameraFailure,
            canRetry = canRetryCamera,
            onRetry = onRetryCamera,
        )
    } else if (poseModelState == PoseModelState.Failed && poseModelFailure != null) {
        PoseModelFailureGate(
            message = poseModelFailure,
            onRetry = onRetryPoseModel,
        )
    } else if (hasCameraPermission) {
        CameraPoseView(
            modifier = Modifier.fillMaxSize(),
            onPose = onPose,
            onError = onError,
            onBindError = onBindError,
            onLensChanged = { lens ->
                activeLens = lens
                onLensChanged(lens)
            },
            onPoseModelStateChanged = onPoseModelStateChanged,
            retryToken = retryToken,
        )
        PoseSkeletonOverlay(
            pose = pose,
            modifier = Modifier.fillMaxSize(),
            mirrorFrontCamera = activeLens?.mirrorsPreview ?: true,
        )
        if (poseModelState == PoseModelState.Initializing) {
            PoseModelLoadingOverlay()
        }
    } else {
        PermissionGate(
            status = cameraPermissionStatus,
            onRequest = onRequestPermission,
            onOpenSettings = onOpenPermissionSettings,
        )
    }
}

@Composable
internal fun TrackingScrim() {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = 0.72f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.92f),
                    ),
                ),
            ),
    )
}

@Composable
internal fun ActiveTrackingHud(
    selectedExercise: WorkoutExercise,
    repCount: Int,
    targetReps: Int,
    setIndex: Int,
    targetSets: Int,
    statusText: String,
    statusTone: TrackingStatusTone,
    cameraNotice: String?,
    trackingError: String?,
    metrics: PoseMetrics,
    paused: Boolean,
    onEndWorkout: () -> Unit,
    onTogglePaused: () -> Unit,
    onCameraSwitch: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(RepSpacing.Gutter),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            TrackingMetricPanel(
                label = exerciseLabel(selectedExercise),
                primary = repCount.toString(),
                secondary = stringResource(R.string.tracking_target_reps, targetReps),
                accent = true,
            )
            TrackingMetricPanel(
                label = stringResource(R.string.tracking_set),
                primary = setIndex.toString(),
                secondary = stringResource(R.string.tracking_target_sets, targetSets),
                alignEnd = true,
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            StatusPill(
                text = statusText,
                danger = statusTone == TrackingStatusTone.Danger,
                accent = statusTone == TrackingStatusTone.Accent,
            )
            Spacer(Modifier.height(RepDimens.Dp10))
            cameraNotice?.let {
                StatusPill(text = it, accent = true)
                Spacer(Modifier.height(RepDimens.Dp10))
            }
            trackingError?.let {
                StatusPill(text = it, danger = true)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(RepDimens.Dp12)) {
            AngleStrip(metrics = metrics, paused = paused, exercise = selectedExercise)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                IconTileButton(StopIcon, stringResource(R.string.cd_end_workout), danger = true, onClick = onEndWorkout)
                IconTileButton(
                    icon = if (paused) PlayIcon else PauseIcon,
                    contentDescription = if (paused) stringResource(R.string.cd_resume) else stringResource(R.string.cd_pause),
                    modifier = Modifier.size(RepDimens.Dp88),
                    selected = true,
                    onClick = onTogglePaused,
                )
                IconTileButton(
                    icon = Icons.Outlined.Cameraswitch,
                    contentDescription = stringResource(R.string.cd_front_camera_active),
                    onClick = onCameraSwitch,
                )
            }
        }
    }
}

@Composable
internal fun InvalidTrackingConfig(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RepColors.Background),
        contentAlignment = Alignment.Center,
    ) {
        HudPanel(modifier = Modifier.padding(RepDimens.Dp24)) {
            Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = RepColors.Error, modifier = Modifier.size(RepDimens.Dp34))
            Spacer(Modifier.height(RepDimens.Dp12))
            Text(
                stringResource(R.string.tracking_invalid_exercise_title),
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                stringResource(R.string.tracking_invalid_exercise_body),
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(RepDimens.Dp18))
            PrimaryActionButton(
                text = stringResource(R.string.action_back_to_training),
                icon = SettingsIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onBack,
            )
        }
    }
}

@Composable
private fun TrackingMetricPanel(
    label: String,
    primary: String,
    secondary: String,
    accent: Boolean = false,
    alignEnd: Boolean = false,
) {
    HudPanel(active = accent) {
        Column(horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start) {
            Label(label, accent = accent)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(RepDimens.Dp8)) {
                Text(primary, color = if (accent) RepColors.Volt else RepColors.OnSurface, style = MaterialTheme.typography.displayLarge)
                Text(secondary, color = RepColors.OnSurface, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = RepDimens.Dp10))
            }
        }
    }
}

@Composable
private fun AngleStrip(metrics: PoseMetrics, paused: Boolean, exercise: WorkoutExercise) {
    HudPanel(modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Label(stringResource(R.string.tracking_depth_signal))
                Text(
                    metrics.depthLabel(exercise),
                    color = RepColors.OnSurface,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Label(if (paused) stringResource(R.string.tracking_mode) else stringResource(R.string.tracking_confidence))
                Text(
                    if (paused) stringResource(R.string.tracking_paused_caps) else stringResource(R.string.profile_percent, (metrics.confidence * 100).toInt()),
                    color = if (metrics.isVisibleForTracking(exercise)) RepColors.Volt else RepColors.OnVariant,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
internal fun TrackingCue.label(): String {
    return when (this) {
        TrackingCue.Paused -> stringResource(R.string.tracking_paused)
        TrackingCue.FullBodyInFrame -> stringResource(R.string.tracking_full_body_in_frame)
        TrackingCue.KeepHandsInFrame -> stringResource(R.string.tracking_keep_hands_in_frame)
        TrackingCue.Ready -> stringResource(R.string.tracking_ready)
        TrackingCue.GoodRep -> stringResource(R.string.tracking_good_rep)
        TrackingCue.SetComplete -> stringResource(R.string.tracking_set_complete)
        TrackingCue.WorkoutCompleted -> stringResource(R.string.tracking_workout_completed)
        TrackingCue.StepBackIntoFrame -> stringResource(R.string.tracking_step_back_into_frame)
        TrackingCue.StandTall -> stringResource(R.string.tracking_stand_tall)
        TrackingCue.DriveUp -> stringResource(R.string.tracking_drive_up)
        TrackingCue.GoLower -> stringResource(R.string.tracking_go_lower)
        TrackingCue.LockOutAtTop -> stringResource(R.string.tracking_lock_out_at_top)
        TrackingCue.KeepBodyStraight -> stringResource(R.string.tracking_keep_body_straight)
        TrackingCue.PushUp -> stringResource(R.string.tracking_push_up)
        TrackingCue.KeepChestUp -> stringResource(R.string.tracking_keep_chest_up)
        TrackingCue.PressUp -> stringResource(R.string.tracking_press_up)
        TrackingCue.LowerDown -> stringResource(R.string.tracking_lower_down)
        TrackingCue.CurlUp -> stringResource(R.string.tracking_curl_up)
        TrackingCue.LowerWithControl -> stringResource(R.string.tracking_lower_with_control)
        TrackingCue.LieDownToStart -> stringResource(R.string.tracking_lie_down_to_start)
        TrackingCue.SitUp -> stringResource(R.string.tracking_sit_up)
        TrackingCue.LiftUp -> stringResource(R.string.tracking_lift_up)
        TrackingCue.StartInPlank -> stringResource(R.string.tracking_start_in_plank)
        TrackingCue.TapShoulder -> stringResource(R.string.tracking_tap_shoulder)
        TrackingCue.AlternateSides -> stringResource(R.string.tracking_alternate_sides)
        TrackingCue.HangToStart -> stringResource(R.string.tracking_hang_to_start)
        TrackingCue.ReachOverhead -> stringResource(R.string.tracking_reach_overhead)
        TrackingCue.PullUp -> stringResource(R.string.tracking_pull_up)
        TrackingCue.RaiseLegs -> stringResource(R.string.tracking_raise_legs)
        TrackingCue.LowerLegs -> stringResource(R.string.tracking_lower_legs)
        TrackingCue.DriveKnee -> stringResource(R.string.tracking_drive_knee)
    }
}

@Composable
private fun PoseMetrics.depthLabel(exercise: WorkoutExercise): String {
    return when (exercise) {
        WorkoutExercise.PushUps,
        WorkoutExercise.KneePushUps,
        WorkoutExercise.InclinePushUps,
        WorkoutExercise.WidePushUps,
        WorkoutExercise.DiamondPushUps,
        -> {
            val elbowAngle = averageElbowAngle
            val bodyLine = bodyLineDeviationRatio
            when {
                elbowAngle != null && bodyLine != null -> stringResource(
                    R.string.tracking_elbow_line,
                    elbowAngle.toInt(),
                    (bodyLine * 100f).toInt().coerceAtLeast(0),
                )
                elbowAngle != null -> stringResource(R.string.tracking_elbow_angle, elbowAngle.toInt())
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.PikePushUps,
        WorkoutExercise.PullUps,
        WorkoutExercise.PlankUpDowns,
        WorkoutExercise.TricepsDips,
        WorkoutExercise.BicepCurls,
        -> {
            val elbowAngle = averageElbowAngle
            when {
                elbowAngle != null -> stringResource(R.string.tracking_elbow_angle, elbowAngle.toInt())
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.Crunches,
        WorkoutExercise.SitUps,
        -> {
            val torsoRisePercent = torsoRisePercent()
            when {
                torsoRisePercent != null -> stringResource(R.string.tracking_torso_rise, torsoRisePercent)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.ShoulderTaps,
        WorkoutExercise.WallShoulderTaps,
        -> {
            val tapSignal = shoulderTapSignalPercent()
            when {
                tapSignal != null -> stringResource(R.string.tracking_tap_signal, tapSignal)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.SupermanRaises -> {
            val extensionSignal = supermanExtensionPercent()
            when {
                extensionSignal != null -> stringResource(R.string.tracking_extension_signal, extensionSignal)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.BackExtensions -> {
            val extensionSignal = backExtensionPercent()
            when {
                extensionSignal != null -> stringResource(R.string.tracking_extension_signal, extensionSignal)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.Squats -> {
            val hipRatio = hipToKneeRatio
            val angle = averageKneeAngle
            when {
                hipRatio != null && angle != null -> stringResource(R.string.tracking_knee_hip, angle.toInt(), String.format(Locale.US, "%.2f", hipRatio))
                angle != null -> stringResource(R.string.tracking_knee_angle, angle.toInt())
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.Lunges,
        WorkoutExercise.ReverseLunges,
        WorkoutExercise.SplitSquats,
        -> {
            val hipRatio = hipToKneeRatio
            val angle = listOfNotNull(leftKneeAngle, rightKneeAngle, averageKneeAngle).minOrNull()
            when {
                hipRatio != null && angle != null -> stringResource(R.string.tracking_knee_hip, angle.toInt(), String.format(Locale.US, "%.2f", hipRatio))
                angle != null -> stringResource(R.string.tracking_knee_angle, angle.toInt())
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.LegRaises -> {
            val legRaiseSignal = legRaisePercent()
            when {
                legRaiseSignal != null -> stringResource(R.string.tracking_leg_raise_signal, legRaiseSignal)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
        WorkoutExercise.MountainClimbers -> {
            val kneeDriveSignal = kneeDriveSignalPercent()
            when {
                kneeDriveSignal != null -> stringResource(R.string.tracking_knee_drive_signal, kneeDriveSignal)
                else -> stringResource(R.string.tracking_waiting_for_landmarks)
            }
        }
    }
}

private fun PoseMetrics.torsoRisePercent(): Int? {
    val shoulderY = shoulderCenterY ?: return null
    val hipY = hipCenterY ?: return null
    val height = bodyHeight ?: return null
    return (((hipY - shoulderY) / height.coerceAtLeast(1f)) * 100f).toInt().coerceAtLeast(0)
}

private fun PoseMetrics.shoulderTapSignalPercent(): Int? {
    val leftDistance = leftWristToRightShoulderRatio ?: return null
    val rightDistance = rightWristToLeftShoulderRatio ?: return null
    val closestDistance = minOf(leftDistance, rightDistance)
    val signal = (0.72f - closestDistance) / (0.72f - 0.42f)
    return (signal * 100f).toInt().coerceIn(0, 100)
}

private fun PoseMetrics.supermanExtensionPercent(): Int? {
    val shoulderY = shoulderCenterY ?: return null
    val hipY = hipCenterY ?: return null
    val ankleY = ankleCenterY ?: return null
    val length = bodyLength ?: return null
    val shoulderLift = ((hipY - shoulderY) / length.coerceAtLeast(1f)).coerceAtLeast(0f)
    val ankleLift = ((hipY - ankleY) / length.coerceAtLeast(1f)).coerceAtLeast(0f)
    val shoulderScore = shoulderLift / 0.09f
    val ankleScore = ankleLift / 0.045f
    return (minOf(shoulderScore, ankleScore) * 100f).toInt().coerceIn(0, 100)
}

private fun PoseMetrics.backExtensionPercent(): Int? {
    val shoulderY = shoulderCenterY ?: return null
    val hipY = hipCenterY ?: return null
    val length = bodyLength ?: return null
    val shoulderLift = ((hipY - shoulderY) / length.coerceAtLeast(1f)).coerceAtLeast(0f)
    return ((shoulderLift / 0.09f) * 100f).toInt().coerceIn(0, 100)
}

private fun PoseMetrics.legRaisePercent(): Int? {
    val hipY = hipCenterY ?: return null
    val ankleY = ankleCenterY ?: return null
    val length = bodyLength ?: return null
    val legLift = ((hipY - ankleY) / length.coerceAtLeast(1f)).coerceAtLeast(0f)
    return ((legLift / 0.22f) * 100f).toInt().coerceIn(0, 100)
}

private fun PoseMetrics.kneeDriveSignalPercent(): Int? {
    val leftDistance = leftKneeToShoulderRatio ?: return null
    val rightDistance = rightKneeToShoulderRatio ?: return null
    val closestDistance = minOf(leftDistance, rightDistance)
    val signal = (0.68f - closestDistance) / (0.68f - 0.42f)
    return (signal * 100f).toInt().coerceIn(0, 100)
}

@Composable
private fun PermissionGate(
    status: CameraPermissionStatus,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val permanentlyDenied = status == CameraPermissionStatus.PermanentlyDenied
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        HudPanel(modifier = Modifier.padding(RepDimens.Dp24)) {
            Icon(CameraIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp34))
            Spacer(Modifier.height(RepDimens.Dp12))
            Text(
                if (permanentlyDenied) {
                    stringResource(R.string.tracking_camera_permission_blocked)
                } else {
                    stringResource(R.string.tracking_camera_required)
                },
                color = RepColors.OnSurface,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                when (status) {
                    CameraPermissionStatus.PermanentlyDenied -> stringResource(R.string.tracking_camera_permission_settings_body)
                    CameraPermissionStatus.Denied -> stringResource(R.string.tracking_camera_permission_denied_body)
                    else -> stringResource(R.string.tracking_camera_required_body)
                },
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(RepDimens.Dp18))
            PrimaryActionButton(
                text = if (permanentlyDenied) stringResource(R.string.action_open_settings) else stringResource(R.string.action_allow_camera),
                icon = CameraIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = if (permanentlyDenied) onOpenSettings else onRequest,
            )
        }
    }
}

@Composable
private fun CameraFailureGate(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        HudPanel(modifier = Modifier.padding(RepDimens.Dp24)) {
            Icon(CameraIcon, contentDescription = null, tint = RepColors.Error, modifier = Modifier.size(RepDimens.Dp34))
            Spacer(Modifier.height(RepDimens.Dp12))
            Text(stringResource(R.string.tracking_camera_setup_failed), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
            Text(
                message,
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (canRetry) {
                Spacer(Modifier.height(RepDimens.Dp18))
                PrimaryActionButton(
                    text = stringResource(R.string.action_retry),
                    icon = CameraIcon,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onRetry,
                )
            }
        }
    }
}

@Composable
private fun PoseModelLoadingOverlay() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        HudPanel(modifier = Modifier.padding(RepDimens.Dp24)) {
            Icon(CameraIcon, contentDescription = null, tint = RepColors.Volt, modifier = Modifier.size(RepDimens.Dp34))
            Spacer(Modifier.height(RepDimens.Dp12))
            Text(stringResource(R.string.tracking_pose_model_loading), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.tracking_pose_model_loading_body),
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun PoseModelFailureGate(
    message: String,
    onRetry: () -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        HudPanel(modifier = Modifier.padding(RepDimens.Dp24)) {
            Icon(CameraIcon, contentDescription = null, tint = RepColors.Error, modifier = Modifier.size(RepDimens.Dp34))
            Spacer(Modifier.height(RepDimens.Dp12))
            Text(stringResource(R.string.tracking_pose_model_failed), color = RepColors.OnSurface, style = MaterialTheme.typography.headlineMedium)
            Text(
                message,
                color = RepColors.OnVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(RepDimens.Dp18))
            PrimaryActionButton(
                text = stringResource(R.string.action_retry),
                icon = CameraIcon,
                modifier = Modifier.fillMaxWidth(),
                onClick = onRetry,
            )
        }
    }
}
