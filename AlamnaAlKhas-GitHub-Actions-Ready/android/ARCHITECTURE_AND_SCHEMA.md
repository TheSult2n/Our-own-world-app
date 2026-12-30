# Architecture & Database Schema — عالمنا الخاص

## Clean Architecture Layers
```
com.alamnalkhas.app
├── AlamnalkhasApp.kt              # Application bootstrap + Notification channels
├── MainActivity.kt                # Edge-to-edge host, RTL/LTR provider, presence
├── di/AppContainer.kt             # Singleton FirebaseAuth, Firestore (enterprise DB ID), Storage, FCM
├── data/
│   ├── model/Models.kt            # Kotlin data classes matching firebase-blueprint.json
│   ├── repository/
│   │   ├── AuthRepository.kt      # Auth, email verification, presence, FCM token sync
│   │   ├── ChatRepository.kt      # Real-time snapshots, batches, typing, reactions, reports
│   │   └── StorageRepository.kt   # Avatar, image, video, voice, and file uploads
│   ├── fcm/AlamnalkhasMessagingService.kt
│   ├── audio/VoiceRecorderPlayer.kt
│   └── local/PreferencesRepository.kt
└── ui/
    ├── theme/TelegramTheme.kt     # Customized Material 3 light & dark Telegram palette
    ├── components/TelegramComponents.kt
    ├── navigation/Routes.kt & AppNavHost.kt
    └── screens/                   # Auth, Chats, ChatRoom, Contacts, Calls, Settings, Profile,
                                   # NewChat, CreateGroup, CreateChannel, Search
```

## Firestore Collection Structure
| Path | Purpose | Security Rule Summary |
|---|---|---|
| `/users/{userId}` | Public directory (no PII) | Signed-in read; owner update |
| `/users/{userId}/private/info` | Email, phone, FCM token, settings | Owner-only read/write |
| `/users/{userId}/contacts/{contactUid}` | Saved contacts | Owner-only |
| `/users/{userId}/blocks/{blockedUid}` | Blocked users | Owner-only |
| `/users/{userId}/chatRefs/{chatId}` | Ordered chat inbox index | Owner read; chat member updates preview |
| `/chats/{chatId}` | Direct / Group / Channel / Saved metadata | Member or public channel read |
| `/chats/{chatId}/members/{memberUid}` | Master access gate + typing state | Verified membership |
| `/chats/{chatId}/messages/{messageId}` | Real-time messages & reactions | Member read; sender edit/delete; channel owner/admin post |
| `/calls/{callId}` | Voice/video call log | Caller or callee only |
| `/reports/{reportId}` | Abuse/spam reports | Create-only by signed-in reporter |

## Storage Paths
- `/avatars/{userId}/{fileName}` (images ≤ 5 MB)
- `/chats/{chatId}/images/{fileName}` (images ≤ 10 MB)
- `/chats/{chatId}/videos/{fileName}` (videos ≤ 25 MB)
- `/chats/{chatId}/audio/{fileName}` (audio ≤ 10 MB)
- `/chats/{chatId}/files/{fileName}` (files ≤ 20 MB)
