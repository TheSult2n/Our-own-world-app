package com.alamnalkhas.app.ui.navigation

object Routes {
    const val AUTH = "auth"
    const val CHATS = "chats"
    const val CONTACTS = "contacts"
    const val CALLS = "calls"
    const val SETTINGS = "settings"
    const val NEW_CHAT = "new_chat"
    const val CREATE_GROUP = "create_group"
    const val CREATE_CHANNEL = "create_channel"
    const val SEARCH = "search"
    const val CHAT_ROOM = "chat_room/{chatId}"
    const val PROFILE = "profile/{userId}"

    fun chatRoom(chatId: String) = "chat_room/$chatId"
    fun profile(userId: String) = "profile/$userId"
}
