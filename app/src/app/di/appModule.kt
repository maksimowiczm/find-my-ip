package com.maksimowiczm.findmyip.app.di

import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.core.event.functional.EventStore
import com.maksimowiczm.core.event.functional.NoopEventNotifier
import com.maksimowiczm.core.event.functional.NoopEventStore
import com.maksimowiczm.findmyip.app.ui.home.HomeViewModel
import kotlin.time.Clock
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

val appModule = module {
    uiModule()

    single<Clock> { Clock.System }
    single<NoopEventStore>().bind<EventStore>()
    single<NoopEventNotifier>().bind<EventNotifier>()
}

private fun Module.uiModule() {
    viewModel<HomeViewModel>()
}
