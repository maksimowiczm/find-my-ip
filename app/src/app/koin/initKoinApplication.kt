package com.maksimowiczm.findmyip.app.koin

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.core.event.InMemoryEventNotifier
import com.maksimowiczm.core.event.functional.EventStore
import com.maksimowiczm.core.event.room.EventStoreDao
import com.maksimowiczm.core.event.room.RoomEventStore
import com.maksimowiczm.findmyip.app.room.EventStoreDatabase
import com.maksimowiczm.findmyip.app.room.EventStoreDatabase.Companion.buildDatabase
import com.maksimowiczm.findmyip.capabilities.capabilitiesModule
import com.maksimowiczm.findmyip.core.coreModule
import com.maksimowiczm.findmyip.features.featuresModule
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.databasesDir
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.path
import kotlin.time.Clock
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

fun initKoinApplication(config: KoinAppDeclaration? = null) = koinApplication {
    modules(coreModule, appModule, capabilitiesModule, featuresModule)
    config?.invoke(this)
}

private const val EVENT_STORE_DATABASE_NAME = "EventStore.db"

private val appModule = module {
    single<Clock> { Clock.System }
    single<InMemoryEventNotifier>().bind<EventNotifier>()
    single<EventStoreDao> {
        val dbFile = FileKit.databasesDir / EVENT_STORE_DATABASE_NAME
        Room.databaseBuilder<EventStoreDatabase>(dbFile.path)
            .setDriver(BundledSQLiteDriver())
            .buildDatabase()
            .eventStoreDao
    }
    factory<RoomEventStore>().bind<EventStore>()
}
