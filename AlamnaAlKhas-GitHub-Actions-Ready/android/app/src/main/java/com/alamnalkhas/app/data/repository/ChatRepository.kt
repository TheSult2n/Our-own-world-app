package com.alamnalkhas.app.data.repository

import com.alamnalkhas.app.data.model.CallLogEntry
import com.alamnalkhas.app.data.model.ChatMember
import com.alamnalkhas.app.data.model.ChatMessage
import com.alamnalkhas.app.data.model.ChatRoom
import com.alamnalkhas.app.data.model.ChatType
import com.alamnalkhas.app.data.model.MessageType
import com.alamnalkhas.app.data.model.UserChatRef
import com.alamnalkhas.app.data.model.UserPublic
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class ChatRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val currentUid: String? get() = auth.currentUser?.uid
    private val currentName: String get() = auth.currentUser?.displayName?.ifBlank { "Me" } ?: "Me"

    fun observeUserChats(uid: String): Flow<List<UserChatRef>> = callbackFlow {
        val sub = firestore.collection("users").document(uid)
            .collection("chatRefs")
            .orderBy("isPinned", Query.Direction.DESCENDING)
            .orderBy("lastMessageAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents?.mapNotNull { it.toObject(UserChatRef::class.java) }.orEmpty()
                trySend(list)
            }
        awaitClose { sub.remove() }
    }

    fun observeMessages(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val sub = firestore.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .limit(200)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents?.mapNotNull { it.toObject(ChatMessage::class.java) }.orEmpty()
                trySend(list)
            }
        awaitClose { sub.remove() }
    }

    fun observeMembers(chatId: String): Flow<List<ChatMember>> = callbackFlow {
        val sub = firestore.collection("chats").document(chatId)
            .collection("members")
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val list = snap?.documents?.mapNotNull { it.toObject(ChatMember::class.java) }.orEmpty()
                trySend(list)
            }
        awaitClose { sub.remove() }
    }

    fun observeChatRoom(chatId: String): Flow<ChatRoom?> = callbackFlow {
        val sub = firestore.collection("chats").document(chatId)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                trySend(snap?.toObject(ChatRoom::class.java))
            }
        awaitClose { sub.remove() }
    }

    fun observeDirectoryUsers(): Flow<List<UserPublic>> = callbackFlow {
        val sub = firestore.collection("users")
            .limit(100)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val users = snap?.documents?.mapNotNull { it.toObject(UserPublic::class.java) }.orEmpty()
                trySend(users.filter { it.uid != currentUid })
            }
        awaitClose { sub.remove() }
    }

    fun observeCallLogs(uid: String): Flow<List<CallLogEntry>> = callbackFlow {
        val sub = firestore.collection("calls")
            .whereEqualTo("callerId", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, err ->
                if (err != null) return@addSnapshotListener
                val logs = snap?.documents?.mapNotNull { it.toObject(CallLogEntry::class.java) }.orEmpty()
                trySend(logs)
            }
        awaitClose { sub.remove() }
    }

    suspend fun openOrCreateSavedMessages(): String {
        val uid = currentUid ?: error("Not signed in")
        val chatId = "saved_$uid"
        val chatRef = firestore.collection("chats").document(chatId)
        val snap = chatRef.get().await()
        if (!snap.exists()) {
            val batch = firestore.batch()
            batch.set(
                chatRef,
                mapOf(
                    "id" to chatId,
                    "type" to ChatType.SAVED.raw,
                    "title" to "الرسائل المحفوظة",
                    "description" to "مساحتك السحابية الخاصة للملاحظات والملفات",
                    "photoUrl" to "",
                    "username" to "",
                    "isPublic" to false,
                    "ownerId" to uid,
                    "lastMessageText" to "",
                    "lastMessageType" to "text",
                    "lastMessageSenderId" to uid,
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "memberCount" to 1,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                chatRef.collection("members").document(uid),
                mapOf(
                    "chatId" to chatId,
                    "userId" to uid,
                    "displayName" to currentName.take(80),
                    "role" to "owner",
                    "isTyping" to false,
                    "unreadCount" to 0,
                    "lastReadAt" to FieldValue.serverTimestamp(),
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                firestore.collection("users").document(uid).collection("chatRefs").document(chatId),
                mapOf(
                    "chatId" to chatId,
                    "ownerId" to uid,
                    "type" to ChatType.SAVED.raw,
                    "title" to "الرسائل المحفوظة",
                    "photoUrl" to "",
                    "peerUid" to uid,
                    "lastMessageText" to "",
                    "lastMessageSenderId" to uid,
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "unreadCount" to 0,
                    "isPinned" to true,
                    "isMuted" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
        }
        return chatId
    }

    suspend fun createDirectChat(peer: UserPublic): String {
        val uid = currentUid ?: error("Not signed in")
        val pair = listOf(uid, peer.uid).sorted()
        val chatId = "dm_${pair[0].take(16)}_${pair[1].take(16)}"
        val chatRef = firestore.collection("chats").document(chatId)
        val existing = chatRef.get().await()
        if (existing.exists()) return chatId

        val batch = firestore.batch()
        batch.set(
            chatRef,
            mapOf(
                "id" to chatId,
                "type" to ChatType.DIRECT.raw,
                "title" to peer.displayName.take(100),
                "description" to "",
                "photoUrl" to peer.photoUrl.take(600),
                "username" to "",
                "isPublic" to false,
                "ownerId" to uid,
                "lastMessageText" to "",
                "lastMessageType" to "text",
                "lastMessageSenderId" to "",
                "lastMessageAt" to FieldValue.serverTimestamp(),
                "memberCount" to 2,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(chatRef.collection("members").document(uid), memberMap(chatId, uid, currentName, "owner"))
        batch.set(chatRef.collection("members").document(peer.uid), memberMap(chatId, peer.uid, peer.displayName, "member"))
        batch.set(
            firestore.collection("users").document(uid).collection("chatRefs").document(chatId),
            chatRefMap(chatId, uid, ChatType.DIRECT, peer.displayName, peer.photoUrl, peer.uid)
        )
        batch.set(
            firestore.collection("users").document(peer.uid).collection("chatRefs").document(chatId),
            chatRefMap(chatId, peer.uid, ChatType.DIRECT, currentName, "", uid)
        )
        batch.commit().await()
        return chatId
    }

    suspend fun createGroupOrChannel(
        type: ChatType,
        title: String,
        description: String,
        username: String,
        isPublic: Boolean,
        selectedMembers: List<UserPublic>
    ): String {
        val uid = currentUid ?: error("Not signed in")
        val chatId = "${type.raw}_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val chatRef = firestore.collection("chats").document(chatId)
        val batch = firestore.batch()
        val allCount = 1 + selectedMembers.size

        batch.set(
            chatRef,
            mapOf(
                "id" to chatId,
                "type" to type.raw,
                "title" to title.trim().take(100),
                "description" to description.trim().take(300),
                "photoUrl" to "",
                "username" to username.trim().take(40),
                "isPublic" to isPublic,
                "ownerId" to uid,
                "lastMessageText" to if (type == ChatType.CHANNEL) "تم إنشاء القناة" else "تم إنشاء المجموعة",
                "lastMessageType" to "system",
                "lastMessageSenderId" to uid,
                "lastMessageAt" to FieldValue.serverTimestamp(),
                "memberCount" to allCount,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.set(chatRef.collection("members").document(uid), memberMap(chatId, uid, currentName, "owner"))
        batch.set(
            firestore.collection("users").document(uid).collection("chatRefs").document(chatId),
            chatRefMap(chatId, uid, type, title, "", "")
        )

        selectedMembers.forEach { member ->
            val role = if (type == ChatType.CHANNEL) "subscriber" else "member"
            batch.set(chatRef.collection("members").document(member.uid), memberMap(chatId, member.uid, member.displayName, role))
            batch.set(
                firestore.collection("users").document(member.uid).collection("chatRefs").document(chatId),
                chatRefMap(chatId, member.uid, type, title, "", "")
            )
        }
        batch.commit().await()
        return chatId
    }

    suspend fun sendMessage(
        chatId: String,
        text: String,
        type: MessageType = MessageType.TEXT,
        mediaUrl: String = "",
        mediaName: String = "",
        mediaSize: Long = 0L,
        mediaDurationSec: Int = 0,
        replyToMessageId: String = "",
        replyToPreview: String = "",
        forwardedFromName: String = "",
        memberUids: List<String> = emptyList()
    ) {
        val uid = currentUid ?: error("Not signed in")
        val messageId = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val safeText = text.trim().take(4000)
        val preview = when (type) {
            MessageType.IMAGE -> if (safeText.isNotBlank()) "📷 $safeText" else "📷 صورة"
            MessageType.VIDEO -> "🎥 فيديو"
            MessageType.AUDIO -> "🎤 رسالة صوتية"
            MessageType.FILE -> "📎 ${mediaName.ifBlank { "ملف" }}"
            else -> safeText
        }.take(200)

        val batch = firestore.batch()
        val msgRef = firestore.collection("chats").document(chatId).collection("messages").document(messageId)
        batch.set(
            msgRef,
            mapOf(
                "id" to messageId,
                "chatId" to chatId,
                "senderId" to uid,
                "senderName" to currentName.take(80),
                "type" to type.raw,
                "text" to safeText,
                "mediaUrl" to mediaUrl.take(1000),
                "mediaName" to mediaName.take(160),
                "mediaSize" to mediaSize.coerceAtLeast(0L),
                "mediaDurationSec" to mediaDurationSec.coerceIn(0, 7200),
                "replyToMessageId" to replyToMessageId.take(128),
                "replyToPreview" to replyToPreview.take(160),
                "forwardedFromName" to forwardedFromName.take(80),
                "status" to "sent",
                "reactions" to emptyMap<String, List<String>>(),
                "edited" to false,
                "deleted" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        batch.update(
            firestore.collection("chats").document(chatId),
            mapOf(
                "lastMessageText" to preview,
                "lastMessageType" to type.raw,
                "lastMessageSenderId" to uid,
                "lastMessageAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )

        val targets = memberUids.ifEmpty { listOf(uid) }
        targets.forEach { targetUid ->
            val ref = firestore.collection("users").document(targetUid).collection("chatRefs").document(chatId)
            val updates = mutableMapOf<String, Any>(
                "lastMessageText" to preview,
                "lastMessageSenderId" to uid,
                "lastMessageAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (targetUid != uid) {
                updates["unreadCount"] = FieldValue.increment(1)
            }
            batch.update(ref, updates)
        }
        batch.commit().await()
    }

    suspend fun editMessage(chatId: String, messageId: String, newText: String) {
        firestore.collection("chats").document(chatId).collection("messages").document(messageId).update(
            mapOf(
                "text" to newText.trim().take(4000),
                "edited" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun deleteMessage(chatId: String, messageId: String) {
        firestore.collection("chats").document(chatId).collection("messages").document(messageId).update(
            mapOf(
                "text" to "",
                "deleted" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun toggleReaction(chatId: String, message: ChatMessage, emoji: String) {
        val uid = currentUid ?: return
        val next = message.reactions.toMutableMap()
        val list = next[emoji].orEmpty().toMutableList()
        if (list.contains(uid)) list.remove(uid) else list.add(uid)
        if (list.isEmpty()) next.remove(emoji) else next[emoji] = list.take(50)

        firestore.collection("chats").document(chatId).collection("messages").document(message.id).update(
            mapOf(
                "reactions" to next,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun markChatRead(chatId: String, unreadMessages: List<ChatMessage>) {
        val uid = currentUid ?: return
        val batch = firestore.batch()
        batch.update(
            firestore.collection("users").document(uid).collection("chatRefs").document(chatId),
            mapOf("unreadCount" to 0, "updatedAt" to FieldValue.serverTimestamp())
        )
        unreadMessages.filter { it.senderId != uid && it.status != "read" }.take(25).forEach { msg ->
            batch.update(
                firestore.collection("chats").document(chatId).collection("messages").document(msg.id),
                mapOf("status" to "read", "updatedAt" to FieldValue.serverTimestamp())
            )
        }
        runCatching { batch.commit().await() }
    }

    suspend fun setTyping(chatId: String, typing: Boolean) {
        val uid = currentUid ?: return
        runCatching {
            firestore.collection("chats").document(chatId).collection("members").document(uid)
                .update("isTyping", typing).await()
        }
    }

    suspend fun blockUser(blockedUid: String, reason: String = "Blocked by user") {
        val uid = currentUid ?: return
        firestore.collection("users").document(uid).collection("blocks").document(blockedUid).set(
            mapOf(
                "ownerId" to uid,
                "blockedUid" to blockedUid,
                "reason" to reason.take(200),
                "blockedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun submitReport(targetUserId: String, targetChatId: String, reason: String) {
        val uid = currentUid ?: return
        val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        firestore.collection("reports").document(reportId).set(
            mapOf(
                "id" to reportId,
                "reporterId" to uid,
                "targetUserId" to targetUserId.take(128),
                "targetChatId" to targetChatId.take(128),
                "reason" to reason.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    suspend fun logCall(callee: UserPublic, isVideo: Boolean) {
        val uid = currentUid ?: return
        val callId = "call_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        firestore.collection("calls").document(callId).set(
            mapOf(
                "id" to callId,
                "callerId" to uid,
                "calleeId" to callee.uid,
                "callerName" to currentName.take(80),
                "calleeName" to callee.displayName.take(80),
                "callType" to if (isVideo) "video" else "voice",
                "status" to "ringing",
                "durationSec" to 0,
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private fun memberMap(chatId: String, uid: String, name: String, role: String) = mapOf(
        "chatId" to chatId,
        "userId" to uid,
        "displayName" to name.take(80),
        "role" to role,
        "isTyping" to false,
        "unreadCount" to 0,
        "lastReadAt" to FieldValue.serverTimestamp(),
        "joinedAt" to FieldValue.serverTimestamp()
    )

    private fun chatRefMap(
        chatId: String,
        ownerId: String,
        type: ChatType,
        title: String,
        photoUrl: String,
        peerUid: String
    ) = mapOf(
        "chatId" to chatId,
        "ownerId" to ownerId,
        "type" to type.raw,
        "title" to title.trim().take(100),
        "photoUrl" to photoUrl.take(600),
        "peerUid" to peerUid.take(128),
        "lastMessageText" to "",
        "lastMessageSenderId" to "",
        "lastMessageAt" to FieldValue.serverTimestamp(),
        "unreadCount" to 0,
        "isPinned" to false,
        "isMuted" to false,
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
