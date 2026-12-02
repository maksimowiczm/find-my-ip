package com.maksimowiczm.findmyip.features.provider

import com.maksimowiczm.findmyip.features.provider.add.AddProviderViewModel
import com.maksimowiczm.findmyip.features.provider.list.ProviderListViewModel
import org.koin.core.module.Module
import org.koin.plugin.module.dsl.viewModel

internal fun Module.provider() {
    viewModel<AddProviderViewModel>()
    viewModel<ProviderListViewModel>()
}
