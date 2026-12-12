package com.maksimowiczm.findmyip.app.room

import androidx.room3.*
import com.maksimowiczm.core.room.UuidConverter
import com.maksimowiczm.findmyip.core.history.infrastructure.AddressHistoryDao
import com.maksimowiczm.findmyip.core.history.infrastructure.AddressHistoryEntity
import com.maksimowiczm.findmyip.core.provider.infrastructure.ProviderReadModelDao
import com.maksimowiczm.findmyip.core.provider.infrastructure.ProviderReadModelEntity
import com.maksimowiczm.findmyip.core.provider.infrastructure.RoomJsonProviderStrategyConverter

@Database(
    entities = [AddressHistoryEntity::class, ProviderReadModelEntity::class],
    version = ReadModelDatabase.VERSION,
    exportSchema = false,
)
@ColumnTypeConverters(
    UuidConverter::class,
    RoomJsonIpAddressConverter::class,
    RoomJsonProviderStrategyConverter::class,
    TransportsConverter::class,
)
@ConstructedBy(ReadModelDatabaseConstructor::class)
internal abstract class ReadModelDatabase : RoomDatabase() {
    abstract val addressHistoryDao: AddressHistoryDao
    abstract val providerReadModelDao: ProviderReadModelDao

    companion object {
        const val VERSION = 1

        fun Builder<ReadModelDatabase>.buildDatabase(): ReadModelDatabase = build()
    }
}

@Suppress("KotlinNoActualForExpect")
internal expect object ReadModelDatabaseConstructor : RoomDatabaseConstructor<ReadModelDatabase> {
    override fun initialize(): ReadModelDatabase
}
