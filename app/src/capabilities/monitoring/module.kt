package com.maksimowiczm.findmyip.capabilities.monitoring

import org.koin.core.module.Module
import org.koin.plugin.module.dsl.factory

internal fun Module.monitoring() {
    factory<GetProviderIpAddressUseCase>()
    factory<RefreshProvidersUseCase>()
}
