package com.maksimowiczm.findmyip.features.monitoring.domain

import kotlinx.coroutines.flow.Flow

interface BackgroundServiceScheduler {
    val status: Flow<BackgroundServiceStatus>

    suspend fun schedule(status: BackgroundServiceStatus)
}
