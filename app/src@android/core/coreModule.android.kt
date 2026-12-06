package com.maksimowiczm.findmyip.core

import com.maksimowiczm.findmyip.core.notifications.notifications
import org.koin.core.module.Module

internal actual fun Module.platformFeatures() {
    notifications()
}
