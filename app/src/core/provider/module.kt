package com.maksimowiczm.findmyip.core.provider

import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategyExecutor
import com.maksimowiczm.findmyip.core.provider.infrastrcture.PlainTextStrategyExecutor
import com.maksimowiczm.findmyip.core.provider.infrastrcture.StrategyOrchestrator
import io.ktor.client.HttpClient
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory

internal fun Module.provider() {
    factory<ProviderService>()

    single<HttpClient> { HttpClient() }
    factory<PlainTextStrategyExecutor>()
    factory<StrategyOrchestrator>().bind<ProviderStrategyExecutor>()
}
