package com.alamnalkhas.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alamnalkhas.app.data.model.ChatMessage
import com.alamnalkhas.app.data.model.MessageType
import com.alamnalkhas.app.data.model.UserPrefs
import com.alamnalkhas.app.data.repository.UploadCategory
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.components.MessageStatusIcon
import com.alamnalkhas.app.ui.components.TelegramAvatar
import com.alamnalkhas.app.ui.components.formatShortTime
import com.alamnalkhas.app.ui.theme.TelegramTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatRoomScreen(
    chatId: String,
    container: AppContainer,
    prefs: UserPrefs,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit
) {
    val tg = TelegramTheme.colors
    val scope = rememberCoroutineScope()
    val uid = container.authRepository.currentUser?.uid.orEmpty()

    val room by container.chatRepository.observeChatRoom(chatId).collectAsState(initial = null)
    val members by container.chatRepository.observeMembers(chatId).collectAsState(initial = emptyList())
    val messages by container.chatRepository.observeMessages(chatId).collectAsState(initial = emptyList())
    val listState = rememberLazyListState()

    var composerText by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var editTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var selectedMessageId by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val upload = container.storageRepository.uploadChatMedia(
                    chatId = chatId,
                    category = UploadCategory.IMAGES,
                    uri = uri,
                    extension = "jpg"
                )
                upload.onSuccess { url ->
                    container.chatRepository.sendMessage(
                        chatId = chatId,
                        text = "",
                        type = MessageType.IMAGE,
                        mediaUrl = url,
                        mediaName = "image.jpg",
                        memberUids = members.map { it.userId }
                    )
                }
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
            container.chatRepository.markChatRead(chatId, messages)
        }
    }

    val someoneTyping = members.any { it.userId != uid && it.isTyping }
    val memberUids = members.map { it.userId }
    val isChannelReadOnly = room?.type == "channel" &&
        members.firstOrNull { it.userId == uid }?.role !in listOf("owner", "admin")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tg.wallpaperBase)
            .imePadding()
    ) {
        // Telegram 56dp Top Bar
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = tg.topBarContent)
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        val peerUid = members.firstOrNull { it.userId != uid }?.userId ?: uid
                        onOpenProfile(peerUid)
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelegramAvatar(
                    name = room?.title ?: "محادثة",
                    photoUrl = room?.photoUrl.orEmpty(),
                    size = 40.dp,
                    isSavedMessages = room?.type == "saved"
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = room?.title ?: "جاري التحميل…",
                        color = tg.topBarContent,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            someoneTyping -> "يكتب…"
                            room?.type == "saved" -> "مساحتك السحابية الخاصة"
                            room?.type == "group" -> "${room?.memberCount ?: members.size} أعضاء"
                            room?.type == "channel" -> "${room?.memberCount ?: members.size} مشترك"
                            else -> "متصل"
                        },
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.sp
                    )
                }
            }
            if (room?.type == "direct") {
                IconButton(onClick = {
                    val peer = members.firstOrNull { it.userId != uid } ?: return@IconButton
                    scope.launch {
                        container.chatRepository.logCall(
                            callee = com.alamnalkhas.app.data.model.UserPublic(
                                uid = peer.userId,
                                displayName = peer.displayName
                            ),
                            isVideo = false
                        )
                    }
                }) {
                    Icon(Icons.Default.Call, contentDescription = "Call", tint = tg.topBarContent)
                }
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                val isMine = message.senderId == uid
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    val bubbleShape = RoundedCornerShape(
                        topStart = 14.dp,
                        topEnd = 14.dp,
                        bottomStart = if (isMine) 14.dp else 4.dp,
                        bottomEnd = if (isMine) 4.dp else 14.dp
                    )
                    Column(
                        modifier = Modifier
                            .widthIn(max = 290.dp)
                            .clip(bubbleShape)
                            .background(if (isMine) tg.outgoingBubble else tg.incomingBubble)
                            .combinedClickable(
                                onClick = {},
                                onLongClick = { selectedMessageId = message.id }
                            )
                            .padding(horizontal = 11.dp, vertical = 7.dp)
                    ) {
                        if (!isMine && room?.type in listOf("group", "channel")) {
                            Text(
                                text = message.senderName,
                                color = tg.accent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (message.forwardedFromName.isNotBlank()) {
                            Text(
                                text = "مُحوّلة من ${message.forwardedFromName}",
                                color = tg.accent,
                                fontSize = 11.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        if (message.replyToPreview.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .padding(vertical = 3.dp)
                                    .background(tg.accent.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(20.dp)
                                        .background(tg.replyStripe, RoundedCornerShape(2.dp))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = message.replyToPreview,
                                    color = tg.secondaryText,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (message.deleted) {
                            Text(
                                text = "تم حذف هذه الرسالة",
                                color = tg.secondaryText,
                                fontSize = prefs.messageFontSize.sp,
                                fontStyle = FontStyle.Italic
                            )
                        } else {
                            if (message.messageType == MessageType.IMAGE && message.mediaUrl.isNotBlank()) {
                                AsyncImage(
                                    model = message.mediaUrl,
                                    contentDescription = message.mediaName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            if (message.messageType == MessageType.AUDIO && message.mediaUrl.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clickable {
                                            container.voiceRecorderPlayer.playUrl(message.mediaUrl)
                                        }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(tg.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "رسالة صوتية (${message.mediaDurationSec} ث)",
                                        color = tg.primaryText,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                            if (message.text.isNotBlank()) {
                                Text(
                                    text = message.text,
                                    color = tg.primaryText,
                                    fontSize = prefs.messageFontSize.sp,
                                    lineHeight = (prefs.messageFontSize + 6).sp
                                )
                            }
                        }

                        // Reactions row
                        if (message.reactions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                message.reactions.forEach { (emoji, users) ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(tg.accent.copy(alpha = 0.14f))
                                            .clickable {
                                                scope.launch {
                                                    container.chatRepository.toggleReaction(chatId, message, emoji)
                                                }
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$emoji ${users.size}",
                                            fontSize = 11.sp,
                                            color = tg.primaryText
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (message.edited && !message.deleted) {
                                Text(
                                    text = "معدّلة ",
                                    fontSize = 10.sp,
                                    color = if (isMine) tg.outgoingTimestamp else tg.incomingTimestamp
                                )
                            }
                            Text(
                                text = formatShortTime(message.createdAt.toDate()),
                                fontSize = 11.sp,
                                color = if (isMine) tg.outgoingTimestamp else tg.incomingTimestamp
                            )
                            if (isMine) {
                                Spacer(modifier = Modifier.width(3.dp))
                                MessageStatusIcon(status = message.messageStatus, isOutgoingBubble = true)
                            }
                        }
                    }

                    DropdownMenu(
                        expanded = selectedMessageId == message.id,
                        onDismissRequest = { selectedMessageId = null }
                    ) {
                        DropdownMenuItem(
                            text = { Text("👍 تفاعل") },
                            onClick = {
                                selectedMessageId = null
                                scope.launch { container.chatRepository.toggleReaction(chatId, message, "👍") }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("❤️ تفاعل") },
                            onClick = {
                                selectedMessageId = null
                                scope.launch { container.chatRepository.toggleReaction(chatId, message, "❤️") }
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Default.Reply, null) },
                            text = { Text("رد") },
                            onClick = {
                                replyTarget = message
                                selectedMessageId = null
                            }
                        )
                        if (isMine && !message.deleted) {
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Edit, null) },
                                text = { Text("تعديل") },
                                onClick = {
                                    editTarget = message
                                    composerText = message.text
                                    selectedMessageId = null
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = { Icon(Icons.Default.Delete, null, tint = tg.destructive) },
                                text = { Text("حذف", color = tg.destructive) },
                                onClick = {
                                    selectedMessageId = null
                                    scope.launch { container.chatRepository.deleteMessage(chatId, message.id) }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Reply / Edit Banner
        if (replyTarget != null || editTarget != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.surface)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(30.dp)
                        .background(tg.accent, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (editTarget != null) "تعديل الرسالة" else "رد على ${replyTarget?.senderName.orEmpty()}",
                        color = tg.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = editTarget?.text ?: replyTarget?.text.orEmpty(),
                        color = tg.secondaryText,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = {
                    replyTarget = null
                    editTarget = null
                    composerText = ""
                }) {
                    Icon(Icons.Default.Close, null, tint = tg.secondaryText)
                }
            }
        }

        HorizontalDivider(thickness = 0.6.dp, color = tg.divider)

        // Input Composer
        if (isChannelReadOnly) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.surface)
                    .navigationBarsPadding()
                    .height(52.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "القناة للقراءة فقط للمشتركين",
                    color = tg.secondaryText,
                    fontSize = 14.sp
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.inputSurface)
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { mediaPicker.launch("image/*") }) {
                    Icon(Icons.Default.AttachFile, contentDescription = "Attach", tint = tg.secondaryText)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (composerText.isEmpty()) {
                        Text("رسالة", color = tg.secondaryText, fontSize = 16.sp)
                    }
                    BasicTextField(
                        value = composerText,
                        onValueChange = { value ->
                            composerText = value
                            scope.launch { container.chatRepository.setTyping(chatId, value.isNotBlank()) }
                        },
                        textStyle = TextStyle(color = tg.primaryText, fontSize = 16.sp),
                        cursorBrush = SolidColor(tg.accent),
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (composerText.isBlank()) {
                    IconButton(onClick = {
                        if (!isRecording) {
                            runCatching {
                                container.voiceRecorderPlayer.startRecording()
                                isRecording = true
                            }
                        } else {
                            val result = container.voiceRecorderPlayer.stopRecording()
                            isRecording = false
                            if (result != null) {
                                val (file, sec) = result
                                scope.launch {
                                    container.storageRepository.uploadAudioFile(chatId, file)
                                        .onSuccess { url ->
                                            container.chatRepository.sendMessage(
                                                chatId = chatId,
                                                text = "",
                                                type = MessageType.AUDIO,
                                                mediaUrl = url,
                                                mediaName = file.name,
                                                mediaSize = file.length(),
                                                mediaDurationSec = sec,
                                                memberUids = memberUids
                                            )
                                        }
                                }
                            }
                        }
                    }) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = "Voice Message",
                            tint = if (isRecording) tg.destructive else tg.accent
                        )
                    }
                } else {
                    IconButton(onClick = {
                        val textToSend = composerText.trim()
                        val editing = editTarget
                        val replying = replyTarget
                        composerText = ""
                        editTarget = null
                        replyTarget = null
                        scope.launch {
                            container.chatRepository.setTyping(chatId, false)
                            if (editing != null) {
                                container.chatRepository.editMessage(chatId, editing.id, textToSend)
                            } else {
                                container.chatRepository.sendMessage(
                                    chatId = chatId,
                                    text = textToSend,
                                    replyToMessageId = replying?.id.orEmpty(),
                                    replyToPreview = replying?.text.orEmpty(),
                                    memberUids = memberUids
                                )
                            }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = tg.accent)
                    }
                }
            }
        }
    }
}
