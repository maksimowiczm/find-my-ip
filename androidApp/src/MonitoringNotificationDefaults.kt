package com.maksimowiczm.findmyip.app

import com.maksimowiczm.findmyip.R
import com.maksimowiczm.findmyip.features.monitoring.infrastructure.MonitoringNotificationDefaultsProvider

class MonitoringNotificationDefaults : MonitoringNotificationDefaultsProvider {
    override fun icon(): Int = R.drawable.ic_notification_launcher

    override fun channelId(): String = "monitoring_foreground_service"
}
