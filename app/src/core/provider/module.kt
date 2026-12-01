package com.maksimowiczm.findmyip.core.provider

import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.findmyip.core.provider.application.DefaultProviderSeeder
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategyExecutor
import com.maksimowiczm.findmyip.core.provider.infrastrcture.JsonStrategyExecutor
import com.maksimowiczm.findmyip.core.provider.infrastrcture.PlainTextStrategyExecutor
import com.maksimowiczm.findmyip.core.provider.infrastrcture.ProviderReadModelSynchronizer
import com.maksimowiczm.findmyip.core.provider.infrastrcture.StrategyOrchestrator
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

internal fun Module.provider() {
    factory<ProviderService>()

    single<DefaultProviderSeeder>().bind<EventHandler>()
    single<ProviderReadModelSynchronizer>().bind<EventHandler>()
    single<ProviderReadModel> { get<ProviderReadModelSynchronizer>() }

    single<HttpClient> { HttpClient() }
    factory<PlainTextStrategyExecutor>()
    factory<JsonStrategyExecutor>()
    factory<StrategyOrchestrator>().bind<ProviderStrategyExecutor>()
}
