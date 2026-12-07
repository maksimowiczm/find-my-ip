package com.maksimowiczm.findmyip.features.monitoring.domain

import kotlinx.coroutines.flow.Flow

interface PeriodicWorkScheduler {
    val status: Flow<PeriodicWorkSchedule>

    suspend fun schedule(status: PeriodicWorkSchedule)
}
