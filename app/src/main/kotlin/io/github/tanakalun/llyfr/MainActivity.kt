package io.github.tanakalun.llyfr

import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import io.github.tanakalun.llyfr.data.reminder.ReminderExtras
import io.github.tanakalun.llyfr.data.reminder.ReminderNotifier
import io.github.tanakalun.llyfr.data.settings.SettingsStore
import io.github.tanakalun.llyfr.ui.AppTheme

class MainActivity : ComponentActivity() {

    /** 通知点击带来的待办 id，交给 AppContent 导航后清空。 */
    private var pendingTodoId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingTodoId = intent?.getStringExtra(ReminderExtras.EXTRA_NOTE_ID)
        ReminderNotifier.ensureChannel(this)

        setContent {
            val colorMode = SettingsStore.colorMode
            val darkMode = when (colorMode) {
                2, 5 -> true
                0, 3 -> isSystemInDarkTheme()
                else -> false
            }

            DisposableEffect(darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkMode },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkMode },
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                onDispose {}
            }

            AppTheme(
                uiStyle = SettingsStore.uiStyle,
                colorMode = colorMode,
                keyColorIndex = SettingsStore.keyColorIndex,
                paletteStyle = SettingsStore.paletteStyle,
                colorSpec = SettingsStore.colorSpec,
            ) {
                AppContent(
                    pendingTodoId = pendingTodoId,
                    onPendingTodoConsumed = { pendingTodoId = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingTodoId = intent.getStringExtra(ReminderExtras.EXTRA_NOTE_ID)
    }
}
