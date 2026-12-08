package com.maksimowiczm.findmyip.features.monitoring.domain

sealed interface BackgroundServiceStatus {
    data object Disabled : BackgroundServiceStatus

    data object Active : BackgroundServiceStatus
}
