package com.maksimowiczm.findmyip.app.room

import androidx.room3.*
import com.maksimowiczm.core.room.UuidConverter
import com.maksimowiczm.findmyip.features.home.integration.AddressHistoryDao
import com.maksimowiczm.findmyip.features.home.integration.AddressHistoryEntity

@Database(
    entities = [AddressHistoryEntity::class],
    version = ReadModelDatabase.VERSION,
    exportSchema = false,
)
@ColumnTypeConverters(UuidConverter::class, RoomJsonIpAddressConverter::class)
@ConstructedBy(ReadModelDatabaseConstructor::class)
internal abstract class ReadModelDatabase : RoomDatabase() {
    abstract val addressHistoryDao: AddressHistoryDao

    companion object {
        const val VERSION = 1

        fun Builder<ReadModelDatabase>.buildDatabase(): ReadModelDatabase = build()
    }
}

@Suppress("KotlinNoActualForExpect")
internal expect object ReadModelDatabaseConstructor : RoomDatabaseConstructor<ReadModelDatabase> {
    override fun initialize(): ReadModelDatabase
}
