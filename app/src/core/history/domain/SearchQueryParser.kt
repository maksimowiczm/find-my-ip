package com.maksimowiczm.findmyip.core.history.domain

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.toV4AddressOrNull
import com.maksimowiczm.findmyip.core.common.domain.toV6AddressOrNull

class SearchQueryParser {
    /**
     * Parses an address, textual prefix, wildcard, CIDR subnet, or inclusive range.
     *
     * Prefixes and wildcards match canonical address text; exact addresses, subnets, and ranges
     * compare address values. Invalid queries throw [IllegalArgumentException].
     */
    fun parse(query: String): SearchQuery {
        val text = query.trim()
        if (text.isEmpty()) return SearchQuery.Blank

        if ('/' in text) {
            val parts = text.split('/')
            require(parts.size == 2) { "Invalid CIDR query: $query" }
            val address = parseAddress(parts[0])
            val prefixLength =
                parts[1].takeIf { it.isNotEmpty() && it.all { c -> c in '0'..'9' } }?.toIntOrNull()
            require(address != null && prefixLength != null) { "Invalid CIDR query: $query" }
            require(prefixLength in 0..if (address is IpAddress.V4) 32 else 128) {
                "Invalid CIDR prefix length: $query"
            }
            return SearchQuery.Subnet(query, address, prefixLength)
        }

        if ('-' in text) {
            val parts = text.split('-')
            require(parts.size == 2) { "Invalid address range: $query" }
            val start = parseAddress(parts[0])
            val end = parseAddress(parts[1])
            require(
                start != null &&
                    end != null &&
                    compareAddresses(start, end)?.let { it <= 0 } == true,
            ) {
                "Invalid address range: $query"
            }
            return SearchQuery.Range(query, start, end)
        }

        if ('*' in text) {
            require(text.all { it.isAddressCharacter() || it == '*' }) {
                "Invalid wildcard query: $query"
            }
            return SearchQuery.Wildcard(query)
        }

        parseAddress(text)?.let {
            return SearchQuery.Exact(query, it)
        }
        require(isAddressPrefix(text)) { "Invalid address query: $query" }
        return SearchQuery.Prefix(query)
    }
}

private fun Char.isAddressCharacter(): Boolean =
    this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F' || this == '.' || this == ':'

private fun parseAddress(text: String): IpAddress? {
    if (text.any { !it.isAddressCharacter() }) return null
    if (':' !in text) {
        val parts = text.split('.')
        if (parts.size != 4 || parts.any { it.isEmpty() || it.any { c -> c !in '0'..'9' } }) {
            return null
        }
        return text.toV4AddressOrNull()
    }

    val halves = text.split("::")
    if (halves.size > 2) return null
    val left = if (halves[0].isEmpty()) emptyList() else halves[0].split(':')
    val right = if (halves.size == 1 || halves[1].isEmpty()) emptyList() else halves[1].split(':')
    val groups = left + right
    var groupCount = 0
    for ([index, group] in groups.withIndex()) {
        if ('.' in group) {
            if (
                index != groups.lastIndex ||
                    (halves.size == 2 && right.isEmpty()) ||
                    parseAddress(group) !is IpAddress.V4
            )
                return null
            groupCount += 2
        } else {
            if (
                group.isEmpty() ||
                    group.length > 4 ||
                    group.any { it !in '0'..'9' && it !in 'a'..'f' && it !in 'A'..'F' }
            )
                return null
            groupCount++
        }
    }
    if (halves.size == 1 && groupCount != 8 || halves.size == 2 && groupCount >= 8) return null
    return text.toV6AddressOrNull()
}

private fun isAddressPrefix(text: String): Boolean {
    if (text.any { !it.isAddressCharacter() }) return false
    if (':' !in text) {
        val parts = text.split('.')
        return parts.size <= 4 &&
            parts.withIndex().all { [index, part] ->
                (part.isNotEmpty() || index == parts.lastIndex) &&
                    part.all { it in '0'..'9' } &&
                    (part.isEmpty() || part.length <= 3 && part.toInt() <= 255)
            }
    }

    if ('.' in text || text.split("::").size > 2) return false
    val groups = text.split(':')
    return groups.size <= 8 &&
        groups.all { group ->
            group.length <= 4 && group.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }
        }
}
