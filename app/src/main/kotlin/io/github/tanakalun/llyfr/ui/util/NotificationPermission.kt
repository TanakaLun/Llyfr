package io.github.tanakalun.llyfr.ui.util

import android.Manifest
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import io.github.tanakalun.llyfr.data.reminder.ReminderNotifier

/**
 * 启动时补一次通知权限申请。
 * targetSdk≥33 时 POST_NOTIFICATIONS 默认拒绝，不申请则所有提醒通知都会被系统静默丢弃。
 */
@Composable
fun RequestNotificationPermissionOnStart() {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (!ReminderNotifier.hasPermission(context)) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/** 打开本应用的通知设置页（权限被拒后只能由用户手动开启）。 */
fun Context.openNotificationSettings() {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    try {
        startActivity(intent)
    } catch (_: android.content.ActivityNotFoundException) {
        openSettingsIfAvailable(Intent(Settings.ACTION_SETTINGS))
    }
}

/** 打开精确闹钟授权页（Android 12+ 默认不授予，只能由用户手动开启）。 */
fun Context.openExactAlarmSettings() {
    openSettingsIfAvailable(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, "package:$packageName".toUri()))
}

private fun Context.openSettingsIfAvailable(intent: Intent) {
    try {
        startActivity(intent)
    } catch (_: android.content.ActivityNotFoundException) {
        // Some system images do not provide these settings activities.
    }
}
