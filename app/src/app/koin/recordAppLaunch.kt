package com.maksimowiczm.findmyip.app.koin

import com.maksimowiczm.findmyip.core.analytics.application.AnalyticsService
import com.maksimowiczm.findmyip.core.analytics.domain.AnalyticsCommand
import kotlin.time.Clock
import org.koin.core.KoinApplication

suspend fun KoinApplication.recordAppLaunch(versionName: String) {
    koin
        .get<AnalyticsService>()
        .handle(
            AnalyticsCommand.RecordAppLaunch(
                versionName = versionName,
                timestamp = Clock.System.now(),
            ),
        )
}
