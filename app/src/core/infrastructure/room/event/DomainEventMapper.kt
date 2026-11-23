package com.maksimowiczm.findmyip.core.infrastructure.room.event

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.findmyip.core.infrastructure.room.RoomJson.Companion.asRoomJson
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal object DomainEventMapper {
    fun toDomainEvent(entity: DomainEventEntity): DomainEvent = entity.payloadJson.value

    fun toRoomStoredEventEntity(
        event: DomainEvent,
        stream: String,
        dbId: Uuid,
        persistedAtTimestamp: Instant,
    ): DomainEventEntity =
        DomainEventEntity(
            dbId = dbId,
            eventStream = stream,
            payloadJson = event.asRoomJson(),
            persistedAtEpochMs = persistedAtTimestamp.toEpochMilliseconds(),
        )
}
