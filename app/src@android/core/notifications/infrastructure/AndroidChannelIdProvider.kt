package com.maksimowiczm.findmyip.core.notifications.infrastructure

import com.maksimowiczm.findmyip.core.notifications.domain.Notification

fun interface AndroidChannelIdProvider {
    fun channelId(notification: Notification): String
}
