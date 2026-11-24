package com.maksimowiczm.findmyip.core.infrastructure.room.event

import androidx.room3.ColumnTypeConverter
import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.findmyip.core.domain.ConnectionRecordEvent
import com.maksimowiczm.findmyip.core.domain.ProviderEvent
import com.maksimowiczm.findmyip.core.infrastructure.room.RoomJson
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

class RoomJsonDomainEventConverter {
    @ColumnTypeConverter
    fun fromAsJson(value: RoomJson<DomainEvent>) =
        roomEventJson.encodeToString(
            serializer = PolymorphicSerializer(DomainEvent::class),
            value = value.value,
        )

    @ColumnTypeConverter
    fun toAsJson(value: String): RoomJson<DomainEvent> =
        RoomJson(
            roomEventJson.decodeFromString(
                deserializer = PolymorphicSerializer(DomainEvent::class),
                string = value,
            ),
        )

    @OptIn(ExperimentalSerializationApi::class)
    private val roomEventJson = Json {
        serializersModule = SerializersModule {
            polymorphic(DomainEvent::class) {
                subclassesOfSealed<ProviderEvent>()
                subclassesOfSealed<ConnectionRecordEvent>()
            }
        }
        explicitNulls = false
    }
}
