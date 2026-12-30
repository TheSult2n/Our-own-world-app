# عالمنا الخاص — Our Private World (Native Android)

Native Android messaging application built with **Kotlin**, **Jetpack Compose**, **Material 3** (customized to mirror Telegram's visual language), **Firebase Auth**, **Cloud Firestore** (Enterprise database `ai-studio-2a5a79b8-1900-4d33-a1f9-98dc79a675a9`), **Firebase Storage**, and **Firebase Cloud Messaging (FCM)**.

## Highlights
- Package name: `com.alamnalkhas.app`
- Min SDK: `24` (Android 7.0) · Target / Compile SDK: `35` (Android 15)
- Full Arabic (RTL) and English (LTR) support with live direction switching
- Light & Dark Telegram-inspired themes with edge-to-edge system bars
- Persistent 100 MB Firestore offline cache for conversations across restarts
- Strict PII isolation (`/users/{uid}` public directory vs `/users/{uid}/private/info`)

## Missing External File Required Before Building
1. Register Android app `com.alamnalkhas.app` in Firebase project **`learned-thinker-xskhn`**
2. Download `google-services.json` and place it at:
   `android/app/google-services.json`
3. Enable **Email/Password Authentication**, **Firebase Storage**, and **Cloud Messaging** in Firebase Console.

See `FIREBASE_SETUP.md`, `ARCHITECTURE_AND_SCHEMA.md`, and `BUILD_AND_INSTALL_APK.md` for step-by-step instructions.
