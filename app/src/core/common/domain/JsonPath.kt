package com.maksimowiczm.findmyip.core.common.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

@Serializable
data class JsonPath(val segments: List<Segment>) {
    constructor(vararg segments: Segment) : this(segments.toList())

    fun evaluate(input: JsonElement): JsonElement =
        segments.fold(input) { value, segment ->
            when (segment) {
                is Segment.Key -> {
                    require(value is JsonObject) { "Expected a JSON object" }
                    requireNotNull(value[segment.value]) { "JSON key not found: ${segment.value}" }
                }
                is Segment.Index -> {
                    require(value is JsonArray) { "Expected a JSON array" }
                    requireNotNull(value.getOrNull(segment.value)) {
                        "JSON array index out of bounds: ${segment.value}"
                    }
                }
            }
        }

    @Serializable
    sealed interface Segment {
        @Serializable data class Key(val value: String) : Segment

        @Serializable data class Index(val value: Int) : Segment
    }
}
