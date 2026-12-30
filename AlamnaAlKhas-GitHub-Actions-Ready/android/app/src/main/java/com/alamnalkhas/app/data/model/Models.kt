package com.alamnalkhas.app.data.model

import com.google.firebase.Timestamp

enum class ChatType(val raw: String) {
    DIRECT("direct"),
    GROUP("group"),
    CHANNEL("channel"),
    SAVED("saved");

    companion object {
        fun fromRaw(value: String): ChatType = entries.firstOrNull { it.raw == value } ?: DIRECT
    }
}

enum class MessageType(val raw: String) {
    TEXT("text"),
    IMAGE("image"),
    VIDEO("video"),
    AUDIO("audio"),
    FILE("file"),
    SYSTEM("system");

    companion object {
        fun fromRaw(value: String): MessageType = entries.firstOrNull { it.raw == value } ?: TEXT
    }
}

enum class MessageStatus(val raw: String) {
    SENT("sent"),
    DELIVERED("delivered"),
    READ("read");

    companion object {
        fun fromRaw(value: String): MessageStatus = entries.firstOrNull { it.raw == value } ?: SENT
    }
}

enum class ThemeMode(val raw: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromRaw(value: String): ThemeMode = entries.firstOrNull { it.raw == value } ?: LIGHT
    }
}

enum class LastSeenVisibility(val raw: String) {
    EVERYONE("everyone"),
    CONTACTS("contacts"),
    NOBODY("nobody");

    companion object {
        fun fromRaw(value: String): LastSeenVisibility =
            entries.firstOrNull { it.raw == value } ?: EVERYONE
    }
}

data class UserPublic(
    val uid: String = "",
    val displayName: String = "",
    val username: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val isOnline: Boolean = false,
    val showOnlineStatus: Boolean = true,
    val lastSeen: Timestamp = Timestamp.now(),
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)

data class UserPrivate(
    val uid: String = "",
    val email: String = "",
    val phone: String = "",
    val fcmToken: String = "",
    val themeMode: String = "light",
    val wallpaperId: String = "sage_mist",
    val messageFontSize: Int = 15,
    val notificationsEnabled: Boolean = true,
    val readReceiptsEnabled: Boolean = true,
    val lastSeenVisibility: String = "everyone",
    val updatedAt: Timestamp = Timestamp.now()
)

data class UserChatRef(
    val chatId: String = "",
    val ownerId: String = "",
    val type: String = "direct",
    val title: String = "",
    val photoUrl: String = "",
    val peerUid: String = "",
    val lastMessageText: String = "",
    val lastMessageSenderId: String = "",
    val lastMessageAt: Timestamp = Timestamp.now(),
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val updatedAt: Timestamp = Timestamp.now()
) {
    val chatType: ChatType get() = ChatType.fromRaw(type)
}

data class ChatRoom(
    val id: String = "",
    val type: String = "direct",
    val title: String = "",
    val description: String = "",
    val photoUrl: String = "",
    val username: String = "",
    val isPublic: Boolean = false,
    val ownerId: String = "",
    val lastMessageText: String = "",
    val lastMessageType: String = "text",
    val lastMessageSenderId: String = "",
    val lastMessageAt: Timestamp = Timestamp.now(),
    val memberCount: Int = 1,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
)

data class ChatMember(
    val chatId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = "member",
    val isTyping: Boolean = false,
    val unreadCount: Int = 0,
    val lastReadAt: Timestamp = Timestamp.now(),
    val joinedAt: Timestamp = Timestamp.now()
)

data class ChatMessage(
    val id: String = "",
    val chatId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val type: String = "text",
    val text: String = "",
    val mediaUrl: String = "",
    val mediaName: String = "",
    val mediaSize: Long = 0L,
    val mediaDurationSec: Int = 0,
    val replyToMessageId: String = "",
    val replyToPreview: String = "",
    val forwardedFromName: String = "",
    val status: String = "sent",
    val reactions: Map<String, List<String>> = emptyMap(),
    val edited: Boolean = false,
    val deleted: Boolean = false,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
) {
    val messageType: MessageType get() = MessageType.fromRaw(type)
    val messageStatus: MessageStatus get() = MessageStatus.fromRaw(status)
}

data class CallLogEntry(
    val id: String = "",
    val callerId: String = "",
    val calleeId: String = "",
    val callerName: String = "",
    val calleeName: String = "",
    val callType: String = "voice",
    val status: String = "ringing",
    val durationSec: Int = 0,
    val createdAt: Timestamp = Timestamp.now()
)

data class UserPrefs(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val isRtlArabic: Boolean = true,
    val wallpaperId: String = "sage_mist",
    val messageFontSize: Int = 15,
    val notificationsEnabled: Boolean = true,
    val readReceiptsEnabled: Boolean = true,
    val lastSeenVisibility: LastSeenVisibility = LastSeenVisibility.EVERYONE
)
