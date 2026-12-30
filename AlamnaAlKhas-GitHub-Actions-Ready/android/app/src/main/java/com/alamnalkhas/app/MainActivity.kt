package com.alamnalkhas.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.alamnalkhas.app.data.model.ThemeMode
import com.alamnalkhas.app.ui.navigation.AppNavHost
import com.alamnalkhas.app.ui.theme.AlamnaAlKhasTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val container = (application as AlamnalkhasApp).container

        setContent {
            val prefs by container.preferencesRepository.userPrefs.collectAsState(
                initial = container.preferencesRepository.defaultPrefs
            )
            val darkTheme = when (prefs.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            val layoutDirection = if (prefs.isRtlArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

            DisposableEffect(Unit) {
                lifecycleScope.launch { container.authRepository.setPresence(online = true) }
                onDispose {
                    lifecycleScope.launch { container.authRepository.setPresence(online = false) }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                AlamnaAlKhasTheme(darkTheme = darkTheme) {
                    AppNavHost(container = container, prefs = prefs)
                }
            }
        }
    }
}
