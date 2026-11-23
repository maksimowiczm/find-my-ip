package com.maksimowiczm.findmyip.core.infrastructure.room.event

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface EventStoreDao {
    @Query(
        """
        SELECT *
        FROM EventStore
        WHERE eventStream = :stream
        ORDER BY persistedAtEpochMs ASC, rowid ASC
        """,
    )
    suspend fun getAllByStream(stream: String): List<DomainEventEntity>

    @Query(
        """
        SELECT *
        FROM EventStore
        WHERE eventStream = :stream
        ORDER BY persistedAtEpochMs ASC, rowid ASC
        """,
    )
    fun observeAllByStream(stream: String): Flow<List<DomainEventEntity>>

    @Insert suspend fun insertAll(events: List<DomainEventEntity>)
}
