package com.alamnalkhas.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.alamnalkhas.app.data.model.ChatType
import com.alamnalkhas.app.data.model.MessageStatus
import com.alamnalkhas.app.data.model.UserChatRef
import com.alamnalkhas.app.ui.theme.TelegramTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val avatarGradients = listOf(
    listOf(Color(0xFF549CDD), Color(0xFF3976B8)),
    listOf(Color(0xFF5EC271), Color(0xFF3FA053)),
    listOf(Color(0xFFE58C4D), Color(0xFFC96528)),
    listOf(Color(0xFF7B7FE0), Color(0xFF5559BC)),
    listOf(Color(0xFFD96B93), Color(0xFFB5456D)),
    listOf(Color(0xFF47B8C4), Color(0xFF2B8D98))
)

@Composable
fun TelegramAvatar(
    name: String,
    photoUrl: String,
    size: Dp = 52.dp,
    isOnline: Boolean = false,
    isSavedMessages: Boolean = false
) {
    val tg = TelegramTheme.colors
    val gradient = avatarGradients[kotlin.math.abs(name.hashCode()) % avatarGradients.size]
    val initials = name.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }

    Box(modifier = Modifier.size(size)) {
        when {
            isSavedMessages -> {
                Box(
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF56B3F5), Color(0xFF2A90DE)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bookmark,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.48f)
                    )
                }
            }
            photoUrl.isNotBlank() -> {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(gradient)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (size.value * 0.36f).sp
                    )
                }
            }
        }

        if (isOnline && !isSavedMessages) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size * 0.27f)
                    .clip(CircleShape)
                    .background(tg.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(tg.onlineGreen)
            )
        }
    }
}

@Composable
fun MessageStatusIcon(
    status: MessageStatus,
    isOutgoingBubble: Boolean = true
) {
    val tg = TelegramTheme.colors
    val icon = if (status == MessageStatus.SENT) Icons.Default.Done else Icons.Default.DoneAll
    val tint = when {
        status == MessageStatus.READ -> tg.checkRead
        isOutgoingBubble -> tg.checkSent
        else -> tg.secondaryText
    }
    Icon(
        imageVector = icon,
        contentDescription = status.raw,
        tint = tint,
        modifier = Modifier.size(15.dp)
    )
}

@Composable
fun TelegramChatRow(
    chat: UserChatRef,
    isOnline: Boolean,
    isTyping: Boolean,
    currentUid: String,
    onClick: () -> Unit
) {
    val tg = TelegramTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(tg.surface)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TelegramAvatar(
                name = chat.title,
                photoUrl = chat.photoUrl,
                size = 52.dp,
                isOnline = isOnline && chat.chatType == ChatType.DIRECT,
                isSavedMessages = chat.chatType == ChatType.SAVED
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = chat.title,
                        color = tg.primaryText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatShortTime(chat.lastMessageAt.toDate()),
                        color = tg.secondaryText,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val previewText = when {
                        isTyping -> "يكتب الآن…"
                        chat.lastMessageText.isBlank() -> if (chat.chatType == ChatType.SAVED) "رسائلك المحفوظة" else "لا توجد رسائل بعد"
                        chat.lastMessageSenderId == currentUid -> "أنت: ${chat.lastMessageText}"
                        else -> chat.lastMessageText
                    }
                    Text(
                        text = previewText,
                        color = if (isTyping) tg.accent else tg.secondaryText,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (chat.isPinned) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = tg.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        if (chat.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (chat.isMuted) tg.unreadMuted else tg.unreadBadge)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (chat.unreadCount > 99) "99+" else chat.unreadCount.toString(),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = 78.dp),
            thickness = 0.6.dp,
            color = tg.divider
        )
    }
}

fun formatShortTime(date: Date): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(date)
}
