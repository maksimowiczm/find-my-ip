package com.maksimowiczm.findmyip.features.notifications

import org.koin.core.module.Module
import org.koin.plugin.module.dsl.viewModel

fun Module.notifications() {
    viewModel<NotificationsViewModel>()
}
