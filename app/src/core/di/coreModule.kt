package com.maksimowiczm.findmyip.core.di

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.maksimowiczm.core.event.functional.EventStore
import com.maksimowiczm.findmyip.core.application.ConnectionRecordService
import com.maksimowiczm.findmyip.core.application.GetProviderIpAddressUseCase
import com.maksimowiczm.findmyip.core.application.ProviderService
import com.maksimowiczm.findmyip.core.domain.ConnectionTypeObserver
import com.maksimowiczm.findmyip.core.domain.ProviderStrategyExecutor
import com.maksimowiczm.findmyip.core.infrastructure.PlainTextStrategyExecutor
import com.maksimowiczm.findmyip.core.infrastructure.PlatformConnectionTypeObserver
import com.maksimowiczm.findmyip.core.infrastructure.StrategyOrchestrator
import com.maksimowiczm.findmyip.core.infrastructure.room.event.EventStoreDao
import com.maksimowiczm.findmyip.core.infrastructure.room.event.EventStoreDatabase
import com.maksimowiczm.findmyip.core.infrastructure.room.event.EventStoreDatabase.Companion.buildDatabase
import com.maksimowiczm.findmyip.core.infrastructure.room.event.RoomEventStore
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.databasesDir
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.path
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

private const val EVENT_STORE_DATABASE_NAME = "EventStore.db"

private fun Module.infrastructureModule() {
    single<HttpClient> { HttpClient() }
    factory<PlainTextStrategyExecutor>()
    factory<StrategyOrchestrator>().bind<ProviderStrategyExecutor>()
    platformConnectionTypeObserver().bind<ConnectionTypeObserver>()

    single<EventStoreDao> {
        val dbFile = FileKit.databasesDir / EVENT_STORE_DATABASE_NAME
        Room.databaseBuilder<EventStoreDatabase>(dbFile.path)
            .setDriver(BundledSQLiteDriver())
            .buildDatabase()
            .eventStoreDao
    }
    factory<RoomEventStore>().bind<EventStore>()
}

internal expect fun Module.platformConnectionTypeObserver():
    KoinDefinition<PlatformConnectionTypeObserver>
