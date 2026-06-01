# RepCount Privacy Policy And Play Data Safety Draft

This draft reflects the current app implementation. Review it before publishing, and update it whenever analytics, crash reporting, accounts, cloud sync, ads, subscriptions, or backend services are added.

Sources:
- Google Play Data safety overview: https://support.google.com/googleplay/answer/11416267
- Play Console Data safety form guidance: https://support.google.com/googleplay/android-developer/answer/10787469
- Google Play User Data policy: https://support.google.com/googleplay/android-developer/answer/10144311

## Current Data Posture

- RepCount requests camera permission for on-device pose tracking.
- Camera frames are processed on the device and are not saved by the app.
- The app currently does not request the Android Internet permission.
- The app currently has no account system, cloud sync, analytics SDK, ads SDK, or crash reporting SDK.
- Profile details, workout history, routines, and settings are stored locally on the device.
- Android backup and device transfer rules explicitly exclude the local database, DataStore files, and shared preferences.
- Users can export local data as JSON from Profile > Data > Export local data.
- Users can delete saved workouts, routines, and profile details from Profile > Data > Delete local data.

## Privacy Policy Draft

RepCount helps users track workouts with on-device pose detection.

### Information RepCount Uses

RepCount may store the following information locally on your device:

- Optional profile details such as gender, age, height, and weight.
- Workout sessions, including exercise type, set targets, completed reps, timestamps, duration, and estimated calories.
- Saved workout routines and app settings.

RepCount uses your device camera for live pose tracking during workouts. Camera frames are processed on your device to count reps and provide form cues. RepCount does not save workout video or photos.

### How Information Is Used

RepCount uses local information to:

- Count reps and show workout feedback.
- Save workout history.
- Show progress, streaks, and profile-based estimates.
- Export a local copy of your data when you choose to do so.

### Sharing And Collection

In the current app version, RepCount does not transmit personal data, workout data, profile data, camera frames, or analytics data to RepCount servers or third parties.

If you choose Export local data, Android may show a system share sheet. Any destination you choose is controlled by you and by the selected app.

### Data Storage And Backup

RepCount stores app data locally on your device. Android cloud backup and device transfer are configured to exclude RepCount's local database, profile/settings DataStore, and shared preferences.

### Deleting Your Data

You can delete saved workouts, routines, and profile details inside the app from Profile > Data > Delete local data. This deletes local app data on the current device and cannot be undone.

### Children

RepCount is not designed for children and does not knowingly collect children's personal data.

### Changes

If RepCount adds online accounts, cloud sync, analytics, crash reporting, subscriptions, ads, or other data-sharing features, this policy and the Google Play Data safety form must be updated before release.

## Play Console Data Safety Draft

### Data Collection And Sharing

Does the app collect or share required user data types?

Recommended current answer: No.

Rationale: Google Play describes collection as data transmitted off the user's device. The current app processes camera frames on device, stores profile/workout data locally, and does not request Internet permission.

Does the app share user data with third parties?

Recommended current answer: No.

Rationale: There is no third-party transmission path in the current app. User-initiated export uses Android's share sheet and should be described in the privacy policy.

### Data Types To Review

- Camera: accessed for app functionality, processed on device, not collected or shared.
- Health and fitness or app activity: workout sessions are stored locally, not collected or shared.
- Personal info: optional profile details are stored locally, not collected or shared.
- Device identifiers: not collected by current app code.
- Diagnostics: not collected by current app code.

### Security Practices

- Data encrypted in transit: Not applicable while the app has no network transmission.
- Users can request/delete data: No server-side account data exists. The app provides local data deletion from Profile > Data.
- Independent security review: No.

## Release Review Checklist

- Confirm the release manifest still has no Internet permission before answering "No data collected."
- Re-check all bundled SDKs before release; SDK behavior must be included in Play Data safety answers.
- If crash reporting or analytics are added, update this document, the privacy policy URL, and Play Data safety answers.
- If cloud backup is enabled for workout/profile data later, update this document and explain retention/deletion behavior.
- Host the final privacy policy at a stable public URL and add that URL in Play Console.
