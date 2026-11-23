package com.maksimowiczm.findmyip.core.infrastructure.room.event

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.findmyip.core.infrastructure.room.RoomJson
import kotlin.uuid.Uuid

@Entity(
    tableName = "EventStore",
    indices = [Index(value = ["eventStream", "persistedAtEpochMs"])],
)
internal data class DomainEventEntity(
    @PrimaryKey val dbId: Uuid,
    val eventStream: String,
    val payloadJson: RoomJson<DomainEvent>,
    val persistedAtEpochMs: Long,
)
