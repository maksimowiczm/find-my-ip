package com.maksimowiczm.findmyip.core.notifications.domain

fun interface NotificationService {
    suspend fun notify(notification: Notification)
}
