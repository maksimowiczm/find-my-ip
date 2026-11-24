package com.maksimowiczm.core.room

import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationStrategy
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

@Serializable
@JvmInline
value class RoomJson<out T>(val value: T) {
    companion object {
        fun <T> T.asRoomJson(): RoomJson<T> = RoomJson(this)
    }
}

inline fun <reified T> Json.roomJsonToString(
    serializer: SerializationStrategy<T> = serializersModule.serializer(),
    value: RoomJson<T>,
): String =
    encodeToString(
        serializer = serializer,
        value = value.value,
    )

inline fun <reified T> Json.stringToRoomJson(
    deserializer: DeserializationStrategy<T> = serializersModule.serializer(),
    value: String,
): RoomJson<T> = RoomJson(decodeFromString(deserializer = deserializer, string = value))
