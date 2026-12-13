package com.maksimowiczm.findmyip.core.provider

import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategyExecutor
import com.maksimowiczm.findmyip.core.provider.infrastructure.JsonStrategyExecutor
import com.maksimowiczm.findmyip.core.provider.infrastructure.PlainTextStrategyExecutor
import com.maksimowiczm.findmyip.core.provider.infrastructure.ProviderReadModelSynchronizer
import com.maksimowiczm.findmyip.core.provider.infrastructure.StrategyOrchestrator
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

internal fun Module.provider() {
    factory<ProviderService>()

    single<ProviderReadModelSynchronizer>().bind<EventHandler>()
    single<ProviderReadModel> { get<ProviderReadModelSynchronizer>() }

    single<HttpClient> { HttpClient() }
    factory<PlainTextStrategyExecutor>()
    factory<JsonStrategyExecutor>()
    factory<StrategyOrchestrator>().bind<ProviderStrategyExecutor>()
}
