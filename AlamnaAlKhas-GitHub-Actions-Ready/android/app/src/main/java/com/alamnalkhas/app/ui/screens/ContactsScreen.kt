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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.components.TelegramAvatar
import com.alamnalkhas.app.ui.theme.TelegramTheme
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenNewGroup: () -> Unit,
    onOpenNewChannel: () -> Unit
) {
    val tg = TelegramTheme.colors
    val scope = rememberCoroutineScope()
    val users by container.chatRepository.observeDirectoryUsers().collectAsState(initial = emptyList())

    Scaffold(
        containerColor = tg.surface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.topBar)
                    .statusBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = tg.topBarContent)
                }
                Text("جهات الاتصال", color = tg.topBarContent, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenNewGroup).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.GroupAdd, null, tint = tg.accent)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("مجموعة جديدة", color = tg.primaryText, fontSize = 16.sp)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenNewChannel).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Campaign, null, tint = tg.accent)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("قناة جديدة", color = tg.primaryText, fontSize = 16.sp)
                }
                HorizontalDivider(color = tg.divider, thickness = 6.dp)
            }
            items(users, key = { it.uid }) { user ->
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
                    TelegramAvatar(name = user.displayName, photoUrl = user.photoUrl, size = 48.dp, isOnline = user.isOnline)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(user.displayName, color = tg.primaryText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(
                            text = if (user.isOnline) "متصل الآن" else "@${user.username.ifBlank { "user" }}",
                            color = if (user.isOnline) tg.accent else tg.secondaryText,
                            fontSize = 13.sp
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(start = 74.dp), thickness = 0.6.dp, color = tg.divider)
            }
        }
    }
}
