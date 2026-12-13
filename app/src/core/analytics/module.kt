package com.maksimowiczm.findmyip.core.analytics

import com.maksimowiczm.findmyip.core.analytics.application.AnalyticsService
import org.koin.core.module.Module
import org.koin.plugin.module.dsl.factory

internal fun Module.analytics() {
    factory<AnalyticsService>()
}
