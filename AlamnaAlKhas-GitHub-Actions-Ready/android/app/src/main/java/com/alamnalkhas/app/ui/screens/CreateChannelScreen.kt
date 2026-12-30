package com.alamnalkhas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.alamnalkhas.app.data.model.ChatType
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.theme.TelegramTheme
import kotlinx.coroutines.launch

@Composable
fun CreateChannelScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onChannelCreated: (String) -> Unit
) {
    val tg = TelegramTheme.colors
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var isPublic by remember { mutableStateOf(true) }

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
                Text("قناة جديدة", color = tg.topBarContent, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        },
        floatingActionButton = {
            if (title.isNotBlank()) {
                FloatingActionButton(
                    containerColor = tg.accent,
                    contentColor = Color.White,
                    onClick = {
                        scope.launch {
                            val chatId = container.chatRepository.createGroupOrChannel(
                                type = ChatType.CHANNEL,
                                title = title,
                                description = description,
                                username = if (isPublic) username else "",
                                isPublic = isPublic,
                                selectedMembers = emptyList()
                            )
                            onChannelCreated(chatId)
                        }
                    }
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Create Channel")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("اسم القناة") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("الوصف") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("قناة عامة", color = tg.primaryText, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Switch(checked = isPublic, onCheckedChange = { isPublic = it })
            }
            if (isPublic) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("معرّف القناة (username)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
