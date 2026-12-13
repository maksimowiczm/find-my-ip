package com.maksimowiczm.findmyip.features.onboarding

import com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip4.ImportFindMyIp4UseCase
import com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip5.ImportFindMyIp5UseCase
import org.koin.core.module.Module
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.viewModel

internal fun Module.onboarding() {
    factory<ImportFindMyIp4UseCase>()
    factory<ImportFindMyIp5UseCase>()
    viewModel<OnboardingViewModel>()
}
