package com.alamnalkhas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.components.TelegramAvatar
import com.alamnalkhas.app.ui.theme.TelegramTheme
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit
) {
    val tg = TelegramTheme.colors
    val scope = rememberCoroutineScope()
    val uid = container.authRepository.currentUser?.uid.orEmpty()
    val chats by container.chatRepository.observeUserChats(uid).collectAsState(initial = emptyList())
    val users by container.chatRepository.observeDirectoryUsers().collectAsState(initial = emptyList())
    var query by remember { mutableStateOf("") }

    val filteredChats = chats.filter {
        query.isBlank() || it.title.contains(query, ignoreCase = true) || it.lastMessageText.contains(query, ignoreCase = true)
    }
    val filteredUsers = users.filter {
        query.isNotBlank() && (it.displayName.contains(query, ignoreCase = true) || it.username.contains(query, ignoreCase = true))
    }

    Scaffold(
        containerColor = tg.surface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.surface)
                    .statusBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = tg.secondaryText)
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    textStyle = TextStyle(color = tg.primaryText, fontSize = 16.sp),
                    cursorBrush = SolidColor(tg.accent),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (query.isEmpty()) Text("ابحث في المحادثات أو المستخدمين", color = tg.secondaryText, fontSize = 15.sp)
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, null, tint = tg.secondaryText)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (filteredChats.isNotEmpty()) {
                item {
                    HorizontalDivider(color = tg.divider, thickness = 0.6.dp)
                    Text("المحادثات", color = tg.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 6.dp))
                }
                items(filteredChats, key = { "chat_${it.chatId}" }) { chat ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onOpenChat(chat.chatId) }.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelegramAvatar(name = chat.title, photoUrl = chat.photoUrl, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(chat.title, color = tg.primaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text(chat.lastMessageText, color = tg.secondaryText, fontSize = 13.sp, maxLines = 1)
                        }
                    }
                }
            }
            if (filteredUsers.isNotEmpty()) {
                item {
                    Text("البحث العالمي عن المستخدمين", color = tg.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(16.dp, 12.dp, 16.dp, 6.dp))
                }
                items(filteredUsers, key = { "user_${it.uid}" }) { user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                scope.launch {
                                    val chatId = container.chatRepository.createDirectChat(user)
                                    onOpenChat(chatId)
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelegramAvatar(name = user.displayName, photoUrl = user.photoUrl, size = 44.dp, isOnline = user.isOnline)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(user.displayName, color = tg.primaryText, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text("@${user.username.ifBlank { "user" }}", color = tg.secondaryText, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
