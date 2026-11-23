package com.maksimowiczm.findmyip.core.di

import com.maksimowiczm.findmyip.core.application.ConnectionRecordService
import com.maksimowiczm.findmyip.core.application.GetProviderIpAddressUseCase
import com.maksimowiczm.findmyip.core.application.ProviderService
import com.maksimowiczm.findmyip.core.domain.ConnectionTypeObserver
import com.maksimowiczm.findmyip.core.domain.ProviderStrategyExecutor
import com.maksimowiczm.findmyip.core.infrastructure.PlainTextStrategyExecutor
import com.maksimowiczm.findmyip.core.infrastructure.PlatformConnectionTypeObserver
import com.maksimowiczm.findmyip.core.infrastructure.StrategyOrchestrator
import io.ktor.client.HttpClient
import org.koin.core.definition.KoinDefinition
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.factory

val coreModule = module {
    applicationModule()
    infrastructureModule()
}

private fun Module.applicationModule() {
    factory<ConnectionRecordService>()
    factory<ProviderService>()
    factory<GetProviderIpAddressUseCase>()
}

private fun Module.infrastructureModule() {
    single<HttpClient> { HttpClient() }
    factory<PlainTextStrategyExecutor>()
    factory<StrategyOrchestrator>().bind<ProviderStrategyExecutor>()
    platformConnectionTypeObserver().bind<ConnectionTypeObserver>()
}

internal expect fun Module.platformConnectionTypeObserver():
    KoinDefinition<PlatformConnectionTypeObserver>
