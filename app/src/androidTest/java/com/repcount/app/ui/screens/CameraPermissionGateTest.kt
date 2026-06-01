package com.repcount.app.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.repcount.app.R
import com.repcount.app.data.tracking.PoseModelState
import com.repcount.app.ui.design.RepCountTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CameraPermissionGateTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun deniedPermissionShowsRecoveryCopyAndRequestsPermission() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        var requestedPermission = false

        composeRule.setContent {
            RepCountTheme {
                ActiveTrackingCameraLayer(
                    hasCameraPermission = false,
                    pose = null,
                    onPose = {},
                    onError = {},
                    onBindError = {},
                    onLensChanged = {},
                    onPoseModelStateChanged = {},
                    cameraFailure = null,
                    canRetryCamera = false,
                    poseModelState = PoseModelState.Ready,
                    poseModelFailure = null,
                    retryToken = 0,
                    onRetryCamera = {},
                    onRetryPoseModel = {},
                    cameraPermissionStatus = CameraPermissionStatus.Denied,
                    onRequestPermission = { requestedPermission = true },
                    onOpenPermissionSettings = {},
                )
            }
        }

        composeRule
            .onNodeWithText(context.getString(R.string.tracking_camera_permission_denied_body))
            .assertIsDisplayed()
        composeRule
            .onNodeWithText(context.getString(R.string.action_allow_camera))
            .performClick()

        composeRule.runOnIdle {
            assertTrue(requestedPermission)
        }
    }

    @Test
    fun permanentlyDeniedPermissionOpensSettingsRecovery() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        var openedSettings = false

        composeRule.setContent {
            RepCountTheme {
                ActiveTrackingCameraLayer(
                    hasCameraPermission = false,
                    pose = null,
                    onPose = {},
                    onError = {},
                    onBindError = {},
                    onLensChanged = {},
                    onPoseModelStateChanged = {},
                    cameraFailure = null,
                    canRetryCamera = false,
                    poseModelState = PoseModelState.Ready,
                    poseModelFailure = null,
                    retryToken = 0,
                    onRetryCamera = {},
                    onRetryPoseModel = {},
                    cameraPermissionStatus = CameraPermissionStatus.PermanentlyDenied,
                    onRequestPermission = {},
                    onOpenPermissionSettings = { openedSettings = true },
                )
            }
        }

        composeRule
            .onNodeWithText(context.getString(R.string.tracking_camera_permission_blocked))
            .assertIsDisplayed()
        composeRule
            .onNodeWithText(context.getString(R.string.tracking_camera_permission_settings_body))
            .assertIsDisplayed()
        composeRule
            .onNodeWithText(context.getString(R.string.action_open_settings))
            .performClick()

        composeRule.runOnIdle {
            assertTrue(openedSettings)
        }
    }
}
