package com.maksimowiczm.findmyip.features.provider

import org.koin.core.module.Module
import org.koin.plugin.module.dsl.viewModel

internal fun Module.provider() {
    viewModel<ProviderViewModel>()
}
