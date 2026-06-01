# Binary Size Review

Generated from `app/build/outputs/apk/release/app-release-unsigned.apk` after the verified release build on 2026-06-01.

## Current Size

- Debug APK: 125 MB
- Unsigned release APK: 97 MB
- Largest release APK entries:
  - `lib/arm64-v8a/libxeno_native.so`: 21.6 MB
  - `lib/x86/libxeno_native.so`: 19.9 MB
  - `lib/x86_64/libxeno_native.so`: 19.9 MB
  - `lib/armeabi-v7a/libxeno_native.so`: 16.0 MB
  - `assets/mlkit_pose/pose_landmark_detector_full_f16_inf.tflite`: 6.4 MB
  - `assets/mlkit_pose/pose_person_detector_f16.tflite`: 3.0 MB
  - bundled PNG guide/onboarding assets: about 12 MB in source resources

## Tradeoff

RepCount's core product value depends on on-device pose tracking. CameraX itself is not the main binary-size driver; ML Kit Pose Detection contributes the large native runtime and model assets. Keeping pose detection on device avoids sending camera frames to a server and supports the current privacy posture, but it creates a large install artifact.

## Recommended Mitigations

- Prefer Android App Bundle distribution so Play can serve ABI-specific native libraries instead of one APK containing every ABI.
- Keep R8/resource shrinking enabled for release builds.
- Convert suitable PNG assets to WebP once approved image tooling is available.
- Revisit ML Kit dependency choice only if install size becomes a launch blocker; replacing it would require new model quality, latency, privacy, and maintenance validation.
- Do not enable cloud pose inference without revisiting privacy policy, Data Safety answers, network security, and consent flows.
