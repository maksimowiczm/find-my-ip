package com.maksimowiczm.findmyip.app.room

import androidx.room3.*
import com.maksimowiczm.core.room.UuidConverter
import com.maksimowiczm.findmyip.core.history.infrastrcture.AddressHistoryDao
import com.maksimowiczm.findmyip.core.history.infrastrcture.AddressHistoryEntity
import com.maksimowiczm.findmyip.core.provider.infrastrcture.ProviderReadModelDao
import com.maksimowiczm.findmyip.core.provider.infrastrcture.ProviderReadModelEntity
import com.maksimowiczm.findmyip.core.provider.infrastrcture.RoomJsonProviderStrategyConverter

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
