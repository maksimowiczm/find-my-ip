package com.maksimowiczm.findmyip.core

import com.maksimowiczm.findmyip.core.analytics.analytics
import com.maksimowiczm.findmyip.core.connection.connection
import com.maksimowiczm.findmyip.core.history.history
import com.maksimowiczm.findmyip.core.provider.provider
import org.koin.core.module.Module
import org.koin.dsl.module

val coreModule = module {
    analytics()
    connection()
    history()
    provider()
    platformFeatures()
}

internal expect fun Module.platformFeatures()
