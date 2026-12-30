package com.alamnalkhas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamnalkhas.app.data.model.ThemeMode
import com.alamnalkhas.app.data.model.UserPrefs
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.components.TelegramAvatar
import com.alamnalkhas.app.ui.components.TelegramChatRow
import com.alamnalkhas.app.ui.navigation.Routes
import com.alamnalkhas.app.ui.theme.TelegramTheme
import kotlinx.coroutines.launch

@Composable
fun ChatsScreen(
    container: AppContainer,
    prefs: UserPrefs,
    onOpenChat: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onSignedOut: () -> Unit
) {
    val tg = TelegramTheme.colors
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val user = container.authRepository.currentUser
    val uid = user?.uid.orEmpty()

    val chats by container.chatRepository.observeUserChats(uid).collectAsState(initial = emptyList())
    val directory by container.chatRepository.observeDirectoryUsers().collectAsState(initial = emptyList())
    val onlineMap = directory.associateBy { it.uid }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = tg.surface,
                modifier = Modifier.width(300.dp)
            ) {
                // Telegram-style drawer header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tg.topBar)
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelegramAvatar(
                            name = user?.displayName ?: "عالمنا",
                            photoUrl = user?.photoUrl?.toString().orEmpty(),
                            size = 60.dp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            val next = if (prefs.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                            scope.launch { container.preferencesRepository.setThemeMode(next) }
                        }) {
                            Icon(
                                imageVector = if (prefs.themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle theme",
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = user?.displayName?.ifBlank { "مستخدم" } ?: "مستخدم",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = user?.email.orEmpty(),
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.GroupAdd, null, tint = tg.secondaryText) },
                    label = { Text("مجموعة جديدة", color = tg.primaryText) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(Routes.CREATE_GROUP)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Campaign, null, tint = tg.secondaryText) },
                    label = { Text("قناة جديدة", color = tg.primaryText) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(Routes.CREATE_CHANNEL)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Person, null, tint = tg.secondaryText) },
                    label = { Text("جهات الاتصال", color = tg.primaryText) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(Routes.CONTACTS)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Call, null, tint = tg.secondaryText) },
                    label = { Text("المكالمات", color = tg.primaryText) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(Routes.CALLS)
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Bookmark, null, tint = tg.secondaryText) },
                    label = { Text("الرسائل المحفوظة", color = tg.primaryText) },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            val savedId = container.chatRepository.openOrCreateSavedMessages()
                            onOpenChat(savedId)
                        }
                    }
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, null, tint = tg.secondaryText) },
                    label = { Text("الإعدادات", color = tg.primaryText) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onNavigate(Routes.SETTINGS)
                    }
                )
                HorizontalDivider(color = tg.divider, modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Logout, null, tint = tg.destructive) },
                    label = { Text("تسجيل الخروج", color = tg.destructive) },
                    selected = false,
                    onClick = {
                        scope.launch {
                            drawerState.close()
                            container.authRepository.signOut()
                            onSignedOut()
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = tg.background,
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
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu", tint = tg.topBarContent)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "عالمنا الخاص",
                        color = tg.topBarContent,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onNavigate(Routes.SEARCH) }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = tg.topBarContent)
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { onNavigate(Routes.NEW_CHAT) },
                    containerColor = tg.accent,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(56.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "New Chat")
                }
            }
        ) { padding ->
            if (chats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "لا توجد محادثات بعد",
                            color = tg.primaryText,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "اضغط على زر القلم لبدء محادثة أو إنشاء مجموعة",
                            color = tg.secondaryText,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .background(tg.surface)
                ) {
                    items(chats, key = { it.chatId }) { chat ->
                        val peerOnline = onlineMap[chat.peerUid]?.isOnline == true
                        TelegramChatRow(
                            chat = chat,
                            isOnline = peerOnline,
                            isTyping = false,
                            currentUid = uid,
                            onClick = { onOpenChat(chat.chatId) }
                        )
                    }
                }
            }
        }
    }
}
