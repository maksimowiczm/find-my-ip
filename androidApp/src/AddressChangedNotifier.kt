package com.maksimowiczm.findmyip.app

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.core.preferences.UserPreferencesRepository
import com.maksimowiczm.core.preferences.observe
import com.maksimowiczm.findmyip.R
import com.maksimowiczm.findmyip.core.history.domain.ProviderAddressChanged
import com.maksimowiczm.findmyip.core.notifications.domain.NotificationsPreferences
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.resources.*
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.getString

class AddressChangedNotifier(
    private val context: Context,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val providerReadModel: ProviderReadModel,
) : EventHandler {
    override suspend fun handle(event: DomainEvent) {
        if (event !is ProviderAddressChanged) return

        val preferences = userPreferencesRepository.observe<NotificationsPreferences>().first()
        if (preferences !is NotificationsPreferences.Enabled) return
        if (event.providerId !in preferences.providers) return
        if (event.transports.none { it in preferences.transports }) return

        val provider =
            providerReadModel.observeAll().first().firstOrNull { it.id == event.providerId }
                ?: return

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

        val _ = runCatching {
            manager.createNotificationChannel(
                NotificationChannel(
                    NotificationChannelId.ADDRESS_CHANGES,
                    getString(Res.string.notification_channel_address_changes),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )

            val builder =
                Notification.Builder(context, NotificationChannelId.ADDRESS_CHANGES)
                    .setSmallIcon(R.drawable.ic_notification_launcher)
                    .setContentTitle(getString(Res.string.notification_title_address_changed))
                    .setContentText(
                        getString(
                            Res.string.notification_message_address_changed,
                            provider.name,
                            event.address,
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

            manager.notify(
                event.addressHistoryId.value.toInt(),
                builder.build(),
            )
        }
    }
}
