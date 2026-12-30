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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.alamnalkhas.app.ui.components.TelegramAvatar
import com.alamnalkhas.app.ui.theme.TelegramTheme
import kotlinx.coroutines.launch

@Composable
fun CreateGroupScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onGroupCreated: (String) -> Unit
) {
    val tg = TelegramTheme.colors
    val scope = rememberCoroutineScope()
    val users by container.chatRepository.observeDirectoryUsers().collectAsState(initial = emptyList())
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    val selectedUids = remember { mutableStateListOf<String>() }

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
                Text("مجموعة جديدة", color = tg.topBarContent, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        },
        floatingActionButton = {
            if (title.isNotBlank()) {
                FloatingActionButton(
                    containerColor = tg.accent,
                    contentColor = Color.White,
                    onClick = {
                        scope.launch {
                            val selected = users.filter { it.uid in selectedUids }
                            val chatId = container.chatRepository.createGroupOrChannel(
                                type = ChatType.GROUP,
                                title = title,
                                description = description,
                                username = "",
                                isPublic = false,
                                selectedMembers = selected
                            )
                            onGroupCreated(chatId)
                        }
                    }
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Create Group")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم المجموعة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف المجموعة (اختياري)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                text = "اختر الأعضاء (${selectedUids.size})",
                color = tg.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            LazyColumn {
                items(users, key = { it.uid }) { user ->
                    val checked = user.uid in selectedUids
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) selectedUids.remove(user.uid) else selectedUids.add(user.uid)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = {
                                if (checked) selectedUids.remove(user.uid) else selectedUids.add(user.uid)
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TelegramAvatar(name = user.displayName, photoUrl = user.photoUrl, size = 44.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(user.displayName, color = tg.primaryText, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
