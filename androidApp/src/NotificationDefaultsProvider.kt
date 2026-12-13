package com.maksimowiczm.findmyip.app

import com.maksimowiczm.findmyip.R
import com.maksimowiczm.findmyip.core.notifications.domain.Notification
import com.maksimowiczm.findmyip.core.notifications.infrastructure.AndroidChannelIdProvider
import com.maksimowiczm.findmyip.core.notifications.infrastructure.AndroidNotificationIconProvider

class NotificationDefaultsProvider :
    AndroidNotificationIconProvider, AndroidChannelIdProvider {
    override fun icon(notification: Notification) =
        when (notification) {
            is Notification.AddressChanged -> R.drawable.ic_notification_launcher
        }

    override fun channelId(notification: Notification): String =
        when (notification) {
            is Notification.AddressChanged -> "address_changed"
        }
}
