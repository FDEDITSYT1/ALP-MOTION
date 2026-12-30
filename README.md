# ALP MOTION

ALP MOTION is a native Android video-editing project. The first milestone establishes a reliable Android app shell, video selection, and in-app playback before adding editing operations.

## Current milestone

- Native Android app using Kotlin and Jetpack Compose.
- Select a video from the device using Android's system picker.
- Preview and play/pause the selected clip with AndroidX Media3.
- Dark editor-style workspace and a starter timeline layout.
- GitHub Actions workflow builds a debug APK and publishes it as a downloadable workflow artifact.

## Build the APK

1. Open the **Actions** tab in this repository.
2. Select **Android APK**.
3. Choose **Run workflow** (or let a push start the build).
4. Open the completed run and download **alp-motion-debug-apk** from Artifacts.
5. Install the debug APK on an Android device. Android may ask you to allow installation from the browser or file manager.

The debug APK is for testing. A signed release build and an update mechanism will be configured separately.

## Roadmap

1. Video import, preview, and playback (current foundation).
2. Clip timeline, trim, split, and multiple tracks.
3. Keyframes, transitions, and GPU-based effects.
4. Color grading, masks, and speed controls.
5. Export settings and performance optimization.

Desktop After Effects plug-ins are not Android-compatible packages. Similar effects must be implemented specifically for Android and tested on target devices.
