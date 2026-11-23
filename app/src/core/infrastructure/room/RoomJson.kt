package com.maksimowiczm.findmyip.core.infrastructure.room

import kotlin.jvm.JvmInline
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
@JvmInline
value class RoomJson<out T>(val value: T) {
    companion object {
        fun <T> T.asRoomJson(): RoomJson<T> = RoomJson(this)
    }
}

object RoomJsonConverter {
    inline fun <reified T> from(value: RoomJson<T>): String = Json.encodeToString(value.value)

    inline fun <reified T> to(value: String): RoomJson<T> = RoomJson(Json.decodeFromString(value))
}
