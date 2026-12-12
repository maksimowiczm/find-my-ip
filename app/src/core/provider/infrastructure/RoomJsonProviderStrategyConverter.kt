package com.maksimowiczm.findmyip.core.provider.infrastructure

import androidx.room3.ColumnTypeConverter
import com.maksimowiczm.core.room.RoomJson
import com.maksimowiczm.core.room.roomJsonToString
import com.maksimowiczm.core.room.stringToRoomJson
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategy
import kotlinx.serialization.json.Json

class RoomJsonProviderStrategyConverter {
    @ColumnTypeConverter
    fun fromRoomJson(value: RoomJson<ProviderStrategy>): String =
        json.roomJsonToString(ProviderStrategy.serializer(), value)

    @ColumnTypeConverter
    fun toRoomJson(value: String): RoomJson<ProviderStrategy> =
        json.stringToRoomJson(ProviderStrategy.serializer(), value)

    private val json = Json {
        explicitNulls = false
    }
}
