package com.maksimowiczm.findmyip.features.home

import org.koin.core.module.Module
import org.koin.plugin.module.dsl.viewModel

internal fun Module.home() {
    viewModel<HomeViewModel>()
}
