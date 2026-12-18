# Woodstone

A native Kotlin + Jetpack Compose to-do app with a Material 3 Expressive-inspired interface.

## Features
- Add, complete, and delete tasks
- All / Active / Completed filters
- Quick task entry and category labels
- Light and dark themes with an in-app toggle
- Spring-based motion for task cards and completion
- Local persistence using Android SharedPreferences
- GitHub Actions workflow that builds a debug APK on every push

## Open in Android Studio
1. Open this repository in Android Studio.
2. Use JDK 17 when prompted.
3. Let Gradle sync, then run the app on your Android phone or emulator.

## Build an APK
Run `gradle :app:assembleDebug`. The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
The GitHub Actions workflow also uploads the debug APK as a downloadable artifact.

## Font
The requested Google Sans Flex font asset is not bundled yet. The app currently uses Android's sans-serif fallback. Add a licensed font file under `app/src/main/res/font/` to apply it.
