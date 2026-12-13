package com.maksimowiczm.findmyip.app.navigation

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import com.maksimowiczm.findmyip.features.monitoring.ui.MonitoringScreen
import com.maksimowiczm.findmyip.features.notifications.NotificationScreen

internal actual fun EntryProviderScope<FindMyIpNavKey>.platformEntries(
    backStack: NavBackStack<FindMyIpNavKey>,
) {
    entry<Notifications> {
        NotificationScreen(
            onBack = {
                if (backStack.lastOrNull() is Notifications) backStack.removeLastOrNull()
            },
        )
    }
    entry<Monitoring> {
        MonitoringScreen(
            onBack = {
                if (backStack.lastOrNull() is Monitoring) backStack.removeLastOrNull()
            },
        )
    }
}

@Composable
internal actual fun onNotifications(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)? = {
    backStack.add(Notifications)
}

@Composable
internal actual fun onMonitoring(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)? = {
    backStack.add(Monitoring)
}

@Composable
internal actual fun onLanguage(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null

    val context = LocalContext.current
    return remember(context) {
        val intent =
            Intent(Settings.ACTION_APP_LOCALE_SETTINGS)
                .setData(Uri.fromParts("package", context.packageName, null))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(context.packageManager) == null) null
        else ({ context.startActivity(intent) })
    }
}
