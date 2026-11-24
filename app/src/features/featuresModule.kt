package com.maksimowiczm.findmyip.features

import com.maksimowiczm.findmyip.features.home.home
import org.koin.dsl.module

val featuresModule = module {
    home()
}
