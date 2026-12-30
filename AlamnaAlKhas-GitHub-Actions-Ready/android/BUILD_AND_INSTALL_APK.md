# Build & Install the APK — عالمنا الخاص

## Prerequisites
- **Android Studio Ladybug (2024.2+)** or newer
- **JDK 17** (bundled with Android Studio)
- Android SDK Platform **35**
- `app/google-services.json` placed inside `app/` (see `FIREBASE_SETUP.md`)

## Option 1: Build & Run from Android Studio
1. Open the `android/` folder in Android Studio (**File → Open → select `android/`**).
2. Wait for Gradle Sync to finish downloading Compose & Firebase BOM dependencies.
3. Connect an Android device (USB debugging enabled) or create an Android Emulator (API 34/35).
4. Click **Run ▶** to install directly, or choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. Debug APK output path:
   `app/build/outputs/apk/debug/app-debug.apk`

## Option 2: Build APK from Command Line
From inside the `android/` directory:
```bash
# Debug APK
./gradlew assembleDebug

# Signed Release APK (configure signingConfigs in app/build.gradle.kts first)
./gradlew assembleRelease
```

## Installing the APK on an Android Phone
### Via ADB (USB)
```bash
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
### Manual Transfer
1. Copy `app-debug.apk` to your phone (USB, Drive, or local share).
2. Tap the APK file on your phone.
3. When prompted, allow **Install unknown apps** for your file manager/browser.
4. Tap **Install** and launch **عالمنا الخاص**.

## Troubleshooting
- **`File google-services.json is missing`**: Download it from Firebase Console (`learned-thinker-xskhn`) for package `com.alamnalkhas.app` and place it at `android/app/google-services.json`.
- **Gradle sync timeout**: Ensure internet access and JDK 17 is selected under **Settings → Build Tools → Gradle**.
- **Notification permission denied on Android 13+**: Enable notifications manually in Android App Info → Notifications.
