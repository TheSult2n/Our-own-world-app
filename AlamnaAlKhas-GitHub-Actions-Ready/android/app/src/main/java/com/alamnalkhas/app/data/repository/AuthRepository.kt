package com.alamnalkhas.app.data.repository

import com.alamnalkhas.app.data.model.UserPrivate
import com.alamnalkhas.app.data.model.UserPublic
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) {
    val currentUser: FirebaseUser? get() = auth.currentUser

    val authStateFlow: Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun registerWithEmail(
        displayName: String,
        username: String,
        email: String,
        password: String
    ): Result<FirebaseUser> = runCatching {
        val cleanName = displayName.trim().take(80)
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "").take(40)
        require(cleanName.isNotEmpty()) { "Display name is required" }
        require(password.length >= 6) { "Password must be at least 6 characters" }

        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("User creation failed")
        user.updateProfile(userProfileChangeRequest { this.displayName = cleanName }).await()
        user.sendEmailVerification().await()

        val fcmToken = runCatching { messaging.token.await() }.getOrDefault("")
        ensureUserDocuments(user, cleanName, cleanUsername, fcmToken)
        user
    }

    suspend fun loginWithEmail(email: String, password: String): Result<FirebaseUser> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val user = result.user ?: error("Authentication failed")
        val fcmToken = runCatching { messaging.token.await() }.getOrDefault("")
        syncTokenAndPresence(user.uid, fcmToken)
        user
    }

    suspend fun signOut() {
        runCatching { setPresence(false) }
        auth.signOut()
    }

    suspend fun ensureUserDocuments(
        user: FirebaseUser,
        displayName: String = user.displayName.orEmpty().ifBlank { "User" },
        username: String = "",
        fcmToken: String = ""
    ) {
        val publicRef = firestore.collection("users").document(user.uid)
        val privateRef = publicRef.collection("private").document("info")
        val batch = firestore.batch()

        val publicData = hashMapOf(
            "uid" to user.uid,
            "displayName" to displayName.take(80),
            "username" to username.take(40),
            "bio" to "",
            "photoUrl" to (user.photoUrl?.toString() ?: "").take(600),
            "isOnline" to true,
            "showOnlineStatus" to true,
            "lastSeen" to FieldValue.serverTimestamp(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        batch.set(publicRef, publicData)

        val privateData = hashMapOf(
            "uid" to user.uid,
            "email" to (user.email ?: "").take(160),
            "phone" to (user.phoneNumber ?: "").take(32),
            "fcmToken" to fcmToken.take(512),
            "themeMode" to "light",
            "wallpaperId" to "sage_mist",
            "messageFontSize" to 15,
            "notificationsEnabled" to true,
            "readReceiptsEnabled" to true,
            "lastSeenVisibility" to "everyone",
            "updatedAt" to FieldValue.serverTimestamp()
        )
        batch.set(privateRef, privateData)
        batch.commit().await()
    }

    suspend fun updatePublicProfile(displayName: String, username: String, bio: String, photoUrl: String) {
        val uid = auth.currentUser?.uid ?: return
        val cleanUsername = username.trim().lowercase().replace(Regex("[^a-z0-9_]"), "").take(40)
        firestore.collection("users").document(uid).update(
            mapOf(
                "displayName" to displayName.trim().take(80),
                "username" to cleanUsername,
                "bio" to bio.trim().take(200),
                "photoUrl" to photoUrl.take(600),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun updatePrivateSettings(fields: Map<String, Any>) {
        val uid = auth.currentUser?.uid ?: return
        val payload = fields.toMutableMap().apply {
            this["updatedAt"] = FieldValue.serverTimestamp()
        }
        firestore.collection("users").document(uid)
            .collection("private").document("info")
            .update(payload).await()
    }

    suspend fun setPresence(online: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        runCatching {
            firestore.collection("users").document(uid).update(
                mapOf(
                    "isOnline" to online,
                    "lastSeen" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    private suspend fun syncTokenAndPresence(uid: String, token: String) {
        runCatching {
            firestore.collection("users").document(uid).update(
                mapOf(
                    "isOnline" to true,
                    "lastSeen" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (token.isNotBlank()) {
                firestore.collection("users").document(uid)
                    .collection("private").document("info")
                    .update(
                        mapOf(
                            "fcmToken" to token.take(512),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
            }
        }
    }

    suspend fun saveFcmToken(token: String) {
        val uid = auth.currentUser?.uid ?: return
        runCatching {
            firestore.collection("users").document(uid)
                .collection("private").document("info")
                .update(
                    mapOf(
                        "fcmToken" to token.take(512),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
        }
    }

    fun observePublicProfile(uid: String): Flow<UserPublic?> = callbackFlow {
        val sub = firestore.collection("users").document(uid)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObject(UserPublic::class.java))
            }
        awaitClose { sub.remove() }
    }

    fun observePrivateSettings(uid: String): Flow<UserPrivate?> = callbackFlow {
        val sub = firestore.collection("users").document(uid)
            .collection("private").document("info")
            .addSnapshotListener { snap, _ ->
                trySend(snap?.toObject(UserPrivate::class.java))
            }
        awaitClose { sub.remove() }
    }
}
