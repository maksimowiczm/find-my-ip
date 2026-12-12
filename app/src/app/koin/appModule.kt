package com.maksimowiczm.findmyip.app.koin

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room3.*
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.maksimowiczm.core.event.EventNotifier
import com.maksimowiczm.core.event.InMemoryEventNotifier
import com.maksimowiczm.core.event.functional.EventStore
import com.maksimowiczm.core.event.room.EventStoreDao
import com.maksimowiczm.core.event.room.RoomEventStore
import com.maksimowiczm.core.preferences.UserPreferenceProvider
import com.maksimowiczm.core.preferences.UserPreferencesRepository
import com.maksimowiczm.core.preferences.UserPreferencesRepositoryImpl
import com.maksimowiczm.findmyip.app.AppViewModel
import com.maksimowiczm.findmyip.app.room.EventStoreDatabase
import com.maksimowiczm.findmyip.app.room.EventStoreDatabase.Companion.buildDatabase
import com.maksimowiczm.findmyip.app.room.ReadModelDatabase
import com.maksimowiczm.findmyip.app.room.ReadModelDatabase.Companion.buildDatabase
import com.maksimowiczm.findmyip.core.history.infrastructure.AddressHistoryDao
import com.maksimowiczm.findmyip.core.provider.infrastructure.ProviderReadModelDao
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.databasesDir
import io.github.vinceglb.filekit.div
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.resolve
import okio.Path.Companion.toPath
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single
import org.koin.plugin.module.dsl.viewModel

private const val EVENT_STORE_DATABASE_NAME = "EventStore.db"
private const val READ_MODEL_DATABASE_NAME = "ReadModel.db"
private const val DATASTORE_NAME = "user_preferences.preferences_pb"

val appModule = module {
    single<InMemoryEventNotifier>().bind<EventNotifier>()
    single<EventStoreDao> {
        val dbFile = FileKit.databasesDir / EVENT_STORE_DATABASE_NAME
        Room.databaseBuilder<EventStoreDatabase>(dbFile.path)
            .setDriver(BundledSQLiteDriver())
            .buildDatabase()
            .eventStoreDao
    }
    factory<RoomEventStore>().bind<EventStore>()
    single<ReadModelDatabase> {
        val dbFile = FileKit.databasesDir / READ_MODEL_DATABASE_NAME
        Room.databaseBuilder<ReadModelDatabase>(dbFile.path)
            .setDriver(BundledSQLiteDriver())
            .buildDatabase()
    }
    factory<AddressHistoryDao> { get<ReadModelDatabase>().addressHistoryDao }
    factory<ProviderReadModelDao> { get<ReadModelDatabase>().providerReadModelDao }

    single {
        PreferenceDataStoreFactory.createWithPath {
            FileKit.databasesDir.resolve(DATASTORE_NAME).path.toPath()
        }
    }
    factory {
        val providers = getAll<UserPreferenceProvider<*>>()
        UserPreferencesRepositoryImpl(*providers.toTypedArray())
    }
        .bind<UserPreferencesRepository>()

    viewModel<AppViewModel>()
}
