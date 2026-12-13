package com.maksimowiczm.findmyip.core.common.domain

import kotlinx.serialization.json.Json

fun String.toJsonPath(): JsonPath {
    require(startsWith('.')) { "JSON path must start with a dot" }
    val segments = mutableListOf<JsonPath.Segment>()
    var position = 1

    fun parseKey() {
        require(position < length) { "Expected a JSON key" }
        if (this[position] == '"') {
            val start = position++
            var closed = false
            while (position < length) {
                when (this[position++]) {
                    '\\' -> {
                        require(position < length) {
                            "Incomplete JSON key escape"
                        }
                        position++
                    }

                    '"' -> {
                        closed = true
                        break
                    }
                }
            }
            require(closed) { "Unterminated JSON key" }
            val key = Json.decodeFromString<String>(substring(start, position))
            segments += JsonPath.Segment.Key(key)
        } else {
            val start = position
            require(this[position].isIdentifierStart()) { "Invalid JSON key" }
            position++
            while (position < length && this[position].isIdentifierPart()) {
                position++
            }
            segments += JsonPath.Segment.Key(substring(start, position))
        }
    }

    fun parseIndex() {
        position++
        val start = position
        while (position < length && this[position] in '0'..'9') {
            position++
        }
        require(
            position in (start + 1)..<length && this[position] == ']',
        ) {
            "Invalid JSON array index"
        }
        val index = substring(start, position).toIntOrNull()
        requireNotNull(index) { "JSON array index is too large" }
        position++
        segments += JsonPath.Segment.Index(index)
    }

    if (position < length && this[position] != '[') parseKey()
    while (position < length) {
        when (this[position]) {
            '[' -> parseIndex()
            '.' -> {
                position++
                require(position < length) { "Expected a JSON path segment" }
                if (this[position] == '[') parseIndex() else parseKey()
            }

            else -> throw IllegalArgumentException("Invalid JSON path")
        }
    }
    return JsonPath(segments)
}

private fun Char.isIdentifierStart(): Boolean = this in 'a'..'z' || this in 'A'..'Z' || this == '_'

private fun Char.isIdentifierPart(): Boolean = isIdentifierStart() || this in '0'..'9'
