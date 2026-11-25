package com.maksimowiczm.findmyip.features

import com.maksimowiczm.findmyip.features.home.home
import com.maksimowiczm.findmyip.features.provider.provider
import org.koin.dsl.module

val featuresModule = module {
    home()
    provider()
}
