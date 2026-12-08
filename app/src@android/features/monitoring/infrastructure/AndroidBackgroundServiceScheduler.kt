package com.maksimowiczm.findmyip.features.monitoring.infrastructure

import android.content.Context
import com.maksimowiczm.findmyip.features.monitoring.domain.BackgroundServiceScheduler
import com.maksimowiczm.findmyip.features.monitoring.domain.BackgroundServiceStatus
import kotlinx.coroutines.flow.Flow

internal class AndroidBackgroundServiceScheduler(
    private val context: Context,
) : BackgroundServiceScheduler {
    override val status: Flow<BackgroundServiceStatus> = MonitoringForegroundService.status

    override suspend fun schedule(status: BackgroundServiceStatus) {
        when (status) {
            BackgroundServiceStatus.Active -> MonitoringForegroundService.start(context)
            BackgroundServiceStatus.Disabled -> MonitoringForegroundService.stop(context)
        }
    }
}
