package com.maksimowiczm.findmyip.features.monitoring.infrastructure

interface MonitoringNotificationDefaultsProvider {
    fun channelId(): String

    fun icon(): Int
}
