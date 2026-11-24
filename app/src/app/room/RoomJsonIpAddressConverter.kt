package com.maksimowiczm.findmyip.app.room

import androidx.room3.*
import com.maksimowiczm.core.room.RoomJson
import com.maksimowiczm.core.room.roomJsonToString
import com.maksimowiczm.core.room.stringToRoomJson
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.IpAddressSerializer
import kotlinx.serialization.json.Json

class RoomJsonIpAddressConverter {
    @ColumnTypeConverter
    fun fromRoomJson(value: RoomJson<IpAddress>): String =
        json.roomJsonToString(IpAddressSerializer, value)

    @ColumnTypeConverter
    fun toRoomJson(value: String): RoomJson<IpAddress> =
        json.stringToRoomJson(IpAddressSerializer, value)

    private val json = Json {
        explicitNulls = false
    }
}
