package com.maksimowiczm.findmyip.features.home

import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.findmyip.features.home.integration.AddressHistorySynchronizer
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

internal fun Module.home() {
    factory<GetProviderIpAddressUseCase>()
    viewModel<HomeViewModel>()

    single<AddressHistorySynchronizer>().bind<EventHandler>()
}
