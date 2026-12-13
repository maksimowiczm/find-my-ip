package com.maksimowiczm.findmyip.capabilities

import com.maksimowiczm.findmyip.capabilities.monitoring.monitoring
import org.koin.dsl.module

val capabilitiesModule = module {
    monitoring()
}
