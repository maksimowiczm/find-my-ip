package com.maksimowiczm.findmyip.core.common.domain

fun String.toIpAddress(): IpAddress {
    val text = trim()
    return if (text.contains(':')) text.toV6Address()
    else if (text.contains('.')) text.toV4Address() else error("Invalid IP address format: $text")
}

fun String.toV4Address(): IpAddress.V4 =
    requireNotNull(toV4AddressOrNull()) { "Invalid IPv4 address" }

fun String.toV4AddressOrNull(): IpAddress.V4? = runCatching {
    val trimmed = this.trim()
    val parts = trimmed.split('.').map { it.toIntOrNull() }
    if (parts.size != 4 || !parts.all { it != null && it in 0..255 }) {
        return null
    }

    var bits = 0u
    for (p in parts) {
        bits = (bits shl 8) or (p!!.toUInt() and 0xFFu)
    }

    IpAddress.V4(bits)
}
    .getOrNull()

fun String.toV6Address(): IpAddress.V6 =
    requireNotNull(toV6AddressOrNull()) { "Invalid IPv6 address" }

fun String.toV6AddressOrNull(): IpAddress.V6? = runCatching {
    val trimmed = this.trim()
    val parts = trimmed.split("::")
    if (parts.size > 2) return null

    val leftParts = if (parts[0].isNotEmpty()) parts[0].split(':') else emptyList()
    val rightParts =
        if (parts.size > 1 && parts[1].isNotEmpty()) parts[1].split(':') else emptyList()

    fun parseGroup(s: String): List<Int>? {
        return if (s.contains('.')) {
            val ipv4Parts = s.split('.').map { it.toIntOrNull() }
            if (ipv4Parts.size != 4 || !ipv4Parts.all { it != null && it in 0..255 }) return null
            val w1 = ((ipv4Parts[0]!! and 0xFF) shl 8) or (ipv4Parts[1]!! and 0xFF)
            val w2 = ((ipv4Parts[2]!! and 0xFF) shl 8) or (ipv4Parts[3]!! and 0xFF)
            listOf(w1, w2)
        } else {
            val value = s.toIntOrNull(16) ?: return null
            if (value !in 0..0xFFFF) return null
            listOf(value)
        }
    }

    val expandedLeft = leftParts.map { parseGroup(it) ?: return null }.flatten()
    val expandedRight = rightParts.map { parseGroup(it) ?: return null }.flatten()

    val missingCount = 8 - (expandedLeft.size + expandedRight.size)
    if (missingCount < 0 && !(parts.size == 1 && expandedLeft.size == 8)) return null

    val g = IntArray(8)
    var idx = 0
    for (p in expandedLeft) {
        g[idx++] = p
    }
    repeat(maxOf(0, missingCount)) { g[idx++] = 0 }
    for (p in expandedRight) {
        g[idx++] = p
    }

    if (idx != 8) return null

    val high =
        ((g[0].toULong() shl 48) or
            (g[1].toULong() shl 32) or
            (g[2].toULong() shl 16) or
            g[3].toULong())
    val low =
        ((g[4].toULong() shl 48) or
            (g[5].toULong() shl 32) or
            (g[6].toULong() shl 16) or
            g[7].toULong())

    IpAddress.V6(high, low)
}
    .getOrNull()
