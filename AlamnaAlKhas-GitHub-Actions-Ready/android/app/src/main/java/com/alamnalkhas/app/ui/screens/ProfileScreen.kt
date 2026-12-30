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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Flag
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.components.TelegramAvatar
import com.alamnalkhas.app.ui.theme.TelegramTheme
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    userId: String,
    container: AppContainer,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit
) {
    val tg = TelegramTheme.colors
    val scope = rememberCoroutineScope()
    val profile by container.authRepository.observePublicProfile(userId).collectAsState(initial = null)
    val isSelf = userId == container.authRepository.currentUser?.uid
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = tg.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.topBar)
                    .statusBarsPadding()
                    .padding(bottom = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = tg.topBarContent)
                    }
                    Text("الملف الشخصي", color = tg.topBarContent, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TelegramAvatar(
                        name = profile?.displayName ?: "مستخدم",
                        photoUrl = profile?.photoUrl.orEmpty(),
                        size = 64.dp,
                        isOnline = profile?.isOnline == true
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(profile?.displayName ?: "—", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (profile?.isOnline == true) "متصل الآن" else "آخر ظهور مؤخراً",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier.fillMaxWidth().background(tg.surface).padding(16.dp)
            ) {
                Text("اسم المستخدم", color = tg.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("@${profile?.username?.ifBlank { "user" } ?: "user"}", color = tg.primaryText, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(14.dp))
                Text("النبذة التعريفية", color = tg.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(profile?.bio?.ifBlank { "لا توجد نبذة بعد" } ?: "لا توجد نبذة بعد", color = tg.primaryText, fontSize = 15.sp)
            }

            if (!isSelf && profile != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tg.surface)
                        .clickable {
                            scope.launch {
                                val chatId = container.chatRepository.createDirectChat(profile!!)
                                onOpenChat(chatId)
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Chat, null, tint = tg.accent)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("إرسال رسالة", color = tg.primaryText, fontSize = 15.sp)
                }
                HorizontalDivider(color = tg.divider, thickness = 0.6.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tg.surface)
                        .clickable {
                            scope.launch {
                                container.chatRepository.blockUser(userId)
                                statusMessage = "تم حظر المستخدم"
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Block, null, tint = tg.destructive)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("حظر المستخدم", color = tg.destructive, fontSize = 15.sp)
                }
                HorizontalDivider(color = tg.divider, thickness = 0.6.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tg.surface)
                        .clickable {
                            scope.launch {
                                container.chatRepository.submitReport(userId, "", "إبلاغ من صفحة الملف الشخصي")
                                statusMessage = "تم إرسال البلاغ للمراجعة"
                            }
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Flag, null, tint = tg.destructive)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text("الإبلاغ عن المستخدم", color = tg.destructive, fontSize = 15.sp)
                }
            }

            if (statusMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = statusMessage.orEmpty(),
                    color = tg.accent,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
