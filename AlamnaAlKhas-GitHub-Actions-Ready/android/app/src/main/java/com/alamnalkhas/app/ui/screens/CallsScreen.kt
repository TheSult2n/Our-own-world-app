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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.components.TelegramAvatar
import com.alamnalkhas.app.ui.components.formatShortTime
import com.alamnalkhas.app.ui.theme.TelegramTheme

@Composable
fun CallsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val tg = TelegramTheme.colors
    val uid = container.authRepository.currentUser?.uid.orEmpty()
    val calls by container.chatRepository.observeCallLogs(uid).collectAsState(initial = emptyList())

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
                Text("المكالمات", color = tg.topBarContent, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    ) { padding ->
        if (calls.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("لا توجد مكالمات حديثة", color = tg.secondaryText, fontSize = 15.sp)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(calls, key = { it.id }) { call ->
                    val otherName = if (call.callerId == uid) call.calleeName else call.callerName
                    val otherUid = if (call.callerId == uid) call.calleeId else call.callerId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProfile(otherUid) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelegramAvatar(name = otherName, photoUrl = "", size = 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(otherName, color = tg.primaryText, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            Text(
                                text = "${call.status} · ${formatShortTime(call.createdAt.toDate())}",
                                color = tg.secondaryText,
                                fontSize = 13.sp
                            )
                        }
                        Icon(
                            imageVector = if (call.callType == "video") Icons.Default.Videocam else Icons.Default.Call,
                            contentDescription = call.callType,
                            tint = tg.accent
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(start = 74.dp), thickness = 0.6.dp, color = tg.divider)
                }
            }
        }
    }
}
