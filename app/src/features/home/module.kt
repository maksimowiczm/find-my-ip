package com.maksimowiczm.findmyip.features.home

import org.koin.core.module.Module
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.viewModel

internal fun Module.home() {
    factory<GetProviderIpAddressUseCase>()
    viewModel<HomeViewModel>()
}
