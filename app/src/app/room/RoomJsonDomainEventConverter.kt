package com.maksimowiczm.findmyip.app.room

import androidx.room3.*
import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.room.RoomJson
import com.maksimowiczm.core.room.roomJsonToString
import com.maksimowiczm.core.room.stringToRoomJson
import com.maksimowiczm.findmyip.core.analytics.domain.AnalyticsEvent
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordEvent
import com.maksimowiczm.findmyip.core.history.domain.SearchHistoryEvent
import com.maksimowiczm.findmyip.core.provider.domain.ProviderEvent
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

class RoomJsonDomainEventConverter {
    @ColumnTypeConverter
    fun fromRoomJson(value: RoomJson<DomainEvent>): String =
        roomEventJson.roomJsonToString(
            PolymorphicSerializer(DomainEvent::class),
            value,
        )

    @ColumnTypeConverter
    fun toRoomJson(
        value: String,
    ): RoomJson<DomainEvent> =
        roomEventJson.stringToRoomJson(
            PolymorphicSerializer(DomainEvent::class),
            value,
        )

    @OptIn(ExperimentalSerializationApi::class)
    private val roomEventJson = Json {
        serializersModule = SerializersModule {
            polymorphic(DomainEvent::class) {
                subclassesOfSealed<ProviderEvent>()
                subclassesOfSealed<ConnectionRecordEvent>()
                subclassesOfSealed<AnalyticsEvent>()
                subclassesOfSealed<SearchHistoryEvent>()
            }
        }
        explicitNulls = false
    }
}
