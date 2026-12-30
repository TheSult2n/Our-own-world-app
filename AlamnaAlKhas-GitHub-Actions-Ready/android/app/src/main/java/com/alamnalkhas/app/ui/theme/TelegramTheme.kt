package com.alamnalkhas.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class TelegramColors(
    val topBar: Color,
    val topBarContent: Color,
    val accent: Color,
    val background: Color,
    val surface: Color,
    val divider: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val incomingBubble: Color,
    val outgoingBubble: Color,
    val outgoingTimestamp: Color,
    val incomingTimestamp: Color,
    val onlineGreen: Color,
    val unreadBadge: Color,
    val unreadMuted: Color,
    val checkSent: Color,
    val checkRead: Color,
    val inputSurface: Color,
    val wallpaperBase: Color,
    val replyStripe: Color,
    val destructive: Color
)

private val LightTelegramColors = TelegramColors(
    topBar = Color(0xFF517DA2),
    topBarContent = Color(0xFFFFFFFF),
    accent = Color(0xFF2AABEE),
    background = Color(0xFFF0F2F5),
    surface = Color(0xFFFFFFFF),
    divider = Color(0xFFE6E9EE),
    primaryText = Color(0xFF17212B),
    secondaryText = Color(0xFF708499),
    incomingBubble = Color(0xFFFFFFFF),
    outgoingBubble = Color(0xFFEFFDE8),
    outgoingTimestamp = Color(0xFF52A84D),
    incomingTimestamp = Color(0xFF8C9AA8),
    onlineGreen = Color(0xFF4DCD5E),
    unreadBadge = Color(0xFF2AABEE),
    unreadMuted = Color(0xFFC5CCD3),
    checkSent = Color(0xFF52A84D),
    checkRead = Color(0xFF2AABEE),
    inputSurface = Color(0xFFFFFFFF),
    wallpaperBase = Color(0xFFD5E3D8),
    replyStripe = Color(0xFF2AABEE),
    destructive = Color(0xFFE53935)
)

private val DarkTelegramColors = TelegramColors(
    topBar = Color(0xFF212D3B),
    topBarContent = Color(0xFFFFFFFF),
    accent = Color(0xFF5288C1),
    background = Color(0xFF0E1621),
    surface = Color(0xFF17212B),
    divider = Color(0xFF101921),
    primaryText = Color(0xFFF5F5F5),
    secondaryText = Color(0xFF7F91A4),
    incomingBubble = Color(0xFF182533),
    outgoingBubble = Color(0xFF2B5278),
    outgoingTimestamp = Color(0xFF83B1DB),
    incomingTimestamp = Color(0xFF6C7F93),
    onlineGreen = Color(0xFF4DCD5E),
    unreadBadge = Color(0xFF3E88C7),
    unreadMuted = Color(0xFF3B4A59),
    checkSent = Color(0xFF7CB2E2),
    checkRead = Color(0xFF5EB5F7),
    inputSurface = Color(0xFF17212B),
    wallpaperBase = Color(0xFF0E1621),
    replyStripe = Color(0xFF5EB5F7),
    destructive = Color(0xFFEF5350)
)

val LocalTelegramColors = staticCompositionLocalOf { LightTelegramColors }

private val TelegramLightScheme = lightColorScheme(
    primary = Color(0xFF2AABEE),
    onPrimary = Color.White,
    secondary = Color(0xFF517DA2),
    background = Color(0xFFF0F2F5),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF17212B),
    onSurface = Color(0xFF17212B),
    error = Color(0xFFE53935)
)

private val TelegramDarkScheme = darkColorScheme(
    primary = Color(0xFF5288C1),
    onPrimary = Color.White,
    secondary = Color(0xFF2B5278),
    background = Color(0xFF0E1621),
    surface = Color(0xFF17212B),
    onBackground = Color(0xFFF5F5F5),
    onSurface = Color(0xFFF5F5F5),
    error = Color(0xFFEF5350)
)

private val TelegramTypography = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Normal)
)

@Composable
fun AlamnaAlKhasTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val tgColors = if (darkTheme) DarkTelegramColors else LightTelegramColors
    val m3Scheme = if (darkTheme) TelegramDarkScheme else TelegramLightScheme

    CompositionLocalProvider(LocalTelegramColors provides tgColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = TelegramTypography,
            content = content
        )
    }
}

object TelegramTheme {
    val colors: TelegramColors
        @Composable get() = LocalTelegramColors.current
}
