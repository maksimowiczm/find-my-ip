package com.maksimowiczm.findmyip.features

import com.maksimowiczm.findmyip.features.home.home
import com.maksimowiczm.findmyip.features.provider.provider
import org.koin.core.module.Module
import org.koin.dsl.module

val featuresModule = module {
    home()
    provider()
    platformFeatures()
}

expect fun Module.platformFeatures()
