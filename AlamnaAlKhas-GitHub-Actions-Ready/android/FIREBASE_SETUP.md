# Firebase Setup Guide — عالمنا الخاص

Your Firebase project has already been provisioned:
- **Project ID**: `learned-thinker-xskhn`
- **Firestore Database ID**: `ai-studio-2a5a79b8-1900-4d33-a1f9-98dc79a675a9`
- **Storage Bucket**: `learned-thinker-xskhn.firebasestorage.app`
- **Messaging Sender ID**: `313065492326`

## Step 1: Add the Android App in Firebase Console
1. Open `https://console.firebase.google.com/project/learned-thinker-xskhn/settings/general`
2. Click **Add app** → **Android**
3. Enter Package name: `com.alamnalkhas.app`
4. Enter App nickname: `عالمنا الخاص`
5. Optional: Add your Debug SHA-1 certificate (`./gradlew signingReport`) for Google Sign-In
6. Download `google-services.json` and save it to `app/google-services.json`

## Step 2: Enable Required Firebase Services
1. **Authentication** → Sign-in method → Enable **Email/Password** (and **Google** if desired).
   - Note: Security rules enforce `email_verified == true` for writes. When testing email/password accounts, verify the email link or temporarily adjust `isVerified()` only in isolated test environments.
2. **Firebase Storage** → Get started → Deploy `storage.rules` from the project root.
3. **Cloud Messaging (FCM)** → Enabled by default. For background push notifications sent automatically when messages arrive, deploy a Cloud Function (onCreate trigger on `chats/{chatId}/messages/{messageId}`) that looks up recipient `fcmToken` from `users/{uid}/private/info` using the Admin SDK.
4. **Firestore Security Rules & Indexes** → Deploy `firestore.rules` and `firestore.indexes.json` from this project:
   ```bash
   firebase deploy --only firestore:rules,firestore:indexes,storage
   ```

## Security Notice
- Never hardcode service account keys or FCM server keys inside Android client code.
- End-to-end encryption (E2EE) is **not** claimed unless you integrate a dedicated audited key-exchange protocol (such as the Signal Protocol / MLS). Transport encryption (TLS) and server-side encryption at rest are provided by Firebase.
