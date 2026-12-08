package com.maksimowiczm.findmyip.core.notifications.infrastructure

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import com.maksimowiczm.findmyip.core.notifications.domain.Notification
import com.maksimowiczm.findmyip.core.notifications.domain.NotificationService
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.getString

internal class AndroidNotificationService(
    val context: Context,
    val icons: AndroidNotificationIconProvider,
    val channelIdProvider: AndroidChannelIdProvider,
) : NotificationService {
    override suspend fun notify(notification: Notification) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val manager = context.getSystemService<NotificationManager>()
        if (manager == null || !manager.areNotificationsEnabled()) {
            return
        }

        with(manager) {
            when (notification) {
                is Notification.AddressChanged -> notify(notification)
            }
        }
    }

    suspend fun NotificationManager.notify(notification: Notification.AddressChanged) {
        val _ = runCatching {
            val channelId = channelIdProvider.channelId(notification)

            createNotificationChannel(
                NotificationChannel(
                    channelId,
                    getString(Res.string.notification_channel_address_changes),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )

            val builder =
                android.app.Notification.Builder(context, channelId)
                    .setSmallIcon(icons.icon(notification))
                    .setContentTitle(getString(Res.string.notification_title_address_changed))
                    .setContentText(
                        getString(
                            Res.string.notification_message_address_changed,
                            notification.providerName,
                            notification.newAddress,
                        ),
                    )
                    .setAutoCancel(true)
                    .setContentIntent(
                        context.packageManager
                            .getLaunchIntentForPackage(context.packageName)
                            ?.let { intent ->
                                PendingIntent.getActivity(
                                    context,
                                    0,
                                    intent,
                                    PendingIntent.FLAG_UPDATE_CURRENT or
                                        PendingIntent.FLAG_IMMUTABLE,
                                )
                            },
                    )

            notify(
                (notification.addressHistoryId.value % Int.MAX_VALUE).toInt(),
                builder.build(),
            )
        }
    }
}
