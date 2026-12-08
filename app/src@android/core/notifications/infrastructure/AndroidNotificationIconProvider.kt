package com.maksimowiczm.findmyip.core.notifications.infrastructure

import com.maksimowiczm.findmyip.core.notifications.domain.Notification

fun interface AndroidNotificationIconProvider {
    fun icon(notification: Notification): Int
}
