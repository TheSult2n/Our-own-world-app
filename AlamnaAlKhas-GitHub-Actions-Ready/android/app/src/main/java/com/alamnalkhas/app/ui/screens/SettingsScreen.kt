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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamnalkhas.app.data.model.ThemeMode
import com.alamnalkhas.app.data.model.UserPrefs
import com.alamnalkhas.app.di.AppContainer
import com.alamnalkhas.app.ui.components.TelegramAvatar
import com.alamnalkhas.app.ui.theme.TelegramTheme
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    container: AppContainer,
    prefs: UserPrefs,
    onBack: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignedOut: () -> Unit
) {
    val tg = TelegramTheme.colors
    val scope = rememberCoroutineScope()
    val user = container.authRepository.currentUser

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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = tg.topBarContent)
                }
                Text("الإعدادات", color = tg.topBarContent, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.surface)
                    .clickable(onClick = onOpenProfile)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelegramAvatar(name = user?.displayName ?: "أنا", photoUrl = user?.photoUrl?.toString().orEmpty(), size = 56.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(user?.displayName ?: "مستخدم", color = tg.primaryText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(user?.email.orEmpty(), color = tg.secondaryText, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            SectionHeader("المظهر والتخصيص")
            SettingToggle("الوضع الداكن", prefs.themeMode == ThemeMode.DARK) { enabled ->
                scope.launch {
                    val mode = if (enabled) ThemeMode.DARK else ThemeMode.LIGHT
                    container.preferencesRepository.setThemeMode(mode)
                    container.authRepository.updatePrivateSettings(mapOf("themeMode" to mode.raw))
                }
            }
            SettingToggle("اتجاه العربية (RTL)", prefs.isRtlArabic) { enabled ->
                scope.launch { container.preferencesRepository.setRtlArabic(enabled) }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text("حجم خط الرسائل: ${prefs.messageFontSize}sp", color = tg.primaryText, fontSize = 15.sp)
                Slider(
                    value = prefs.messageFontSize.toFloat(),
                    onValueChange = { value ->
                        scope.launch { container.preferencesRepository.setMessageFontSize(value.toInt()) }
                    },
                    valueRange = 12f..22f
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            SectionHeader("الإشعارات والخصوصية")
            SettingToggle("الإشعارات الفورية (FCM)", prefs.notificationsEnabled) { enabled ->
                scope.launch {
                    container.preferencesRepository.setNotificationsEnabled(enabled)
                    container.authRepository.updatePrivateSettings(mapOf("notificationsEnabled" to enabled))
                }
            }
            SettingToggle("إيصالات القراءة", prefs.readReceiptsEnabled) { enabled ->
                scope.launch {
                    container.preferencesRepository.setReadReceiptsEnabled(enabled)
                    container.authRepository.updatePrivateSettings(mapOf("readReceiptsEnabled" to enabled))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(tg.surface)
                    .clickable {
                        scope.launch {
                            container.authRepository.signOut()
                            onSignedOut()
                        }
                    }
                    .padding(16.dp)
            ) {
                Text("تسجيل الخروج", color = tg.destructive, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val tg = TelegramTheme.colors
    Text(
        text = title,
        color = tg.accent,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .fillMaxWidth()
            .background(tg.surface)
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val tg = TelegramTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(tg.surface)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = tg.primaryText, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
    HorizontalDivider(color = tg.divider, thickness = 0.6.dp, modifier = Modifier.padding(start = 16.dp))
}
