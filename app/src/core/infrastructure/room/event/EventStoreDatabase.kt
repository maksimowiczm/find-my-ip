package com.maksimowiczm.findmyip.core.infrastructure.room.event

import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import com.maksimowiczm.findmyip.core.infrastructure.room.UuidConverter

@Database(
    entities = [DomainEventEntity::class],
    version = EventStoreDatabase.VERSION,
    exportSchema = false,
)
@ColumnTypeConverters(UuidConverter::class, RoomJsonDomainEventConverter::class)
@ConstructedBy(EventStoreDatabaseConstructor::class)
internal abstract class EventStoreDatabase : RoomDatabase() {
    abstract val eventStoreDao: EventStoreDao

    companion object {
        const val VERSION = 1

        fun Builder<EventStoreDatabase>.buildDatabase(): EventStoreDatabase = build()
    }
}

@Suppress("KotlinNoActualForExpect")
internal expect object EventStoreDatabaseConstructor : RoomDatabaseConstructor<EventStoreDatabase> {
    override fun initialize(): EventStoreDatabase
}
