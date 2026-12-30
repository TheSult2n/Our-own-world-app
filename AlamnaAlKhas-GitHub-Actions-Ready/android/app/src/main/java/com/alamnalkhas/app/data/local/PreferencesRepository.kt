package com.alamnalkhas.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.alamnalkhas.app.data.model.LastSeenVisibility
import com.alamnalkhas.app.data.model.ThemeMode
import com.alamnalkhas.app.data.model.UserPrefs
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "alamnalkhas_prefs")

class PreferencesRepository(private val context: Context) {

    val defaultPrefs = UserPrefs()

    val userPrefs: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        UserPrefs(
            themeMode = ThemeMode.fromRaw(prefs[KEY_THEME] ?: "light"),
            isRtlArabic = prefs[KEY_RTL] ?: true,
            wallpaperId = prefs[KEY_WALLPAPER] ?: "sage_mist",
            messageFontSize = prefs[KEY_FONT_SIZE] ?: 15,
            notificationsEnabled = prefs[KEY_NOTIFICATIONS] ?: true,
            readReceiptsEnabled = prefs[KEY_READ_RECEIPTS] ?: true,
            lastSeenVisibility = LastSeenVisibility.fromRaw(prefs[KEY_LAST_SEEN] ?: "everyone")
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[KEY_THEME] = mode.raw }
    }

    suspend fun setRtlArabic(enabled: Boolean) {
        context.dataStore.edit { it[KEY_RTL] = enabled }
    }

    suspend fun setWallpaper(wallpaperId: String) {
        context.dataStore.edit { it[KEY_WALLPAPER] = wallpaperId }
    }

    suspend fun setMessageFontSize(sp: Int) {
        context.dataStore.edit { it[KEY_FONT_SIZE] = sp.coerceIn(12, 22) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATIONS] = enabled }
    }

    suspend fun setReadReceiptsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_READ_RECEIPTS] = enabled }
    }

    suspend fun setLastSeenVisibility(value: LastSeenVisibility) {
        context.dataStore.edit { it[KEY_LAST_SEEN] = value.raw }
    }

    companion object {
        private val KEY_THEME = stringPreferencesKey("theme_mode")
        private val KEY_RTL = booleanPreferencesKey("is_rtl_arabic")
        private val KEY_WALLPAPER = stringPreferencesKey("wallpaper_id")
        private val KEY_FONT_SIZE = intPreferencesKey("message_font_size")
        private val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        private val KEY_READ_RECEIPTS = booleanPreferencesKey("read_receipts_enabled")
        private val KEY_LAST_SEEN = stringPreferencesKey("last_seen_visibility")
    }
}
