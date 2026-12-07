package com.maksimowiczm.findmyip.features

import com.maksimowiczm.findmyip.features.monitoring.monitoring
import com.maksimowiczm.findmyip.features.notifications.notifications
import org.koin.core.module.Module

actual fun Module.platformFeatures() {
    monitoring()
    notifications()
}
