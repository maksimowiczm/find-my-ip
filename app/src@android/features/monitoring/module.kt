package com.maksimowiczm.findmyip.features.monitoring

import com.maksimowiczm.findmyip.features.monitoring.domain.BackgroundServiceScheduler
import com.maksimowiczm.findmyip.features.monitoring.domain.PeriodicWorkScheduler
import com.maksimowiczm.findmyip.features.monitoring.infrastructure.AndroidBackgroundServiceScheduler
import com.maksimowiczm.findmyip.features.monitoring.infrastructure.AndroidPeriodicWorkScheduler
import com.maksimowiczm.findmyip.features.monitoring.infrastructure.MonitoringWorker
import com.maksimowiczm.findmyip.features.monitoring.ui.MonitoringViewModel
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel
import org.koin.plugin.module.dsl.worker

internal fun Module.monitoring() {
    single<AndroidBackgroundServiceScheduler>().bind<BackgroundServiceScheduler>()
    single<AndroidPeriodicWorkScheduler>().bind<PeriodicWorkScheduler>()
    worker<MonitoringWorker>()
    viewModel<MonitoringViewModel>()
}
