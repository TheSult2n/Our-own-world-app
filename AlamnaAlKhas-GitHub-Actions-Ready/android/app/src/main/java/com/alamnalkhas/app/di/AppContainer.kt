package com.alamnalkhas.app.di

import android.content.Context
import com.alamnalkhas.app.BuildConfig
import com.alamnalkhas.app.data.audio.VoiceRecorderPlayer
import com.alamnalkhas.app.data.local.PreferencesRepository
import com.alamnalkhas.app.data.repository.AuthRepository
import com.alamnalkhas.app.data.repository.ChatRepository
import com.alamnalkhas.app.data.repository.StorageRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage

/**
 * Lightweight dependency container providing Firebase singletons configured
 * for the provisioned Firestore Enterprise database ID.
 */
class AppContainer(context: Context) {

    val firebaseApp: FirebaseApp = FirebaseApp.getInstance()
    val auth: FirebaseAuth = FirebaseAuth.getInstance(firebaseApp)

    val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(
        firebaseApp,
        BuildConfig.FIRESTORE_DATABASE_ID
    ).apply {
        firestoreSettings = firestoreSettings {
            setLocalCacheSettings(
                PersistentCacheSettings.newBuilder()
                    .setSizeBytes(100L * 1024 * 1024) // 100 MB offline cache
                    .build()
            )
        }
    }

    val storage: FirebaseStorage = FirebaseStorage.getInstance(firebaseApp)
    val messaging: FirebaseMessaging = FirebaseMessaging.getInstance()

    val preferencesRepository = PreferencesRepository(context.applicationContext)
    val authRepository = AuthRepository(auth, firestore, messaging)
    val chatRepository = ChatRepository(auth, firestore)
    val storageRepository = StorageRepository(storage)
    val voiceRecorderPlayer = VoiceRecorderPlayer(context.applicationContext)
}
