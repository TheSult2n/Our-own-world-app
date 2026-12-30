package com.alamnalkhas.app.data.repository

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.UUID

enum class UploadCategory(val folder: String) {
    IMAGES("images"),
    VIDEOS("videos"),
    AUDIO("audio"),
    FILES("files")
}

class StorageRepository(private val storage: FirebaseStorage) {

    suspend fun uploadAvatar(userId: String, uri: Uri): Result<String> = runCatching {
        val ref = storage.reference.child("avatars/$userId/avatar_${UUID.randomUUID()}.jpg")
        ref.putFile(uri).await()
        ref.downloadUrl.await().toString()
    }

    suspend fun uploadChatMedia(
        chatId: String,
        category: UploadCategory,
        uri: Uri,
        extension: String
    ): Result<String> = runCatching {
        val safeExt = extension.lowercase().replace(Regex("[^a-z0-9]"), "").ifBlank { "bin" }
        val ref = storage.reference
            .child("chats/$chatId/${category.folder}/${UUID.randomUUID()}.$safeExt")
        ref.putFile(uri).await()
        ref.downloadUrl.await().toString()
    }

    suspend fun uploadAudioFile(chatId: String, file: File): Result<String> = runCatching {
        val ref = storage.reference
            .child("chats/$chatId/audio/${UUID.randomUUID()}.m4a")
        ref.putFile(Uri.fromFile(file)).await()
        ref.downloadUrl.await().toString()
    }
}
