package com.maksimowiczm.findmyip.core.history.domain

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import kotlinx.serialization.Serializable

@Serializable
sealed interface SearchQuery {
    /** The raw query string, or null for blank queries. */
    val query: String?

    /** Returns whether the address satisfies this query. */
    fun matches(address: IpAddress): Boolean

    /**
     * Represents an empty or blank search query.
     *
     * Used when no search term is provided.
     */
    @Serializable
    data object Blank : SearchQuery {
        override val query: String? = null

        override fun matches(address: IpAddress): Boolean = true
    }

    /**
     * Base interface for non-blank search queries.
     *
     * Guarantees that the query string is non-null.
     */
    @Serializable
    sealed interface NotBlank : SearchQuery {
        override val query: String
    }

    @Serializable
    data class Exact(
        override val query: String,
        val address: IpAddress,
    ) : NotBlank {
        override fun matches(address: IpAddress): Boolean = this.address == address
    }

    /** Matches the beginning of the canonical textual representation of an address. */
    @Serializable
    data class Prefix(override val query: String) : NotBlank {
        override fun matches(address: IpAddress): Boolean =
            address.toString().startsWith(query.trim(), ignoreCase = true)
    }

    /** An asterisk matches any sequence of characters in the canonical address text. */
    @Serializable
    data class Wildcard(override val query: String) : NotBlank {
        override fun matches(address: IpAddress): Boolean {
            val pattern = query.trim().split('*').joinToString(".*") { Regex.escape(it) }
            return Regex(pattern, RegexOption.IGNORE_CASE).matches(address.toString())
        }
    }

    @Serializable
    data class Subnet(
        override val query: String,
        val address: IpAddress,
        val prefixLength: Int,
    ) : NotBlank {
        init {
            require(prefixLength in 0..if (address is IpAddress.V4) 32 else 128)
        }

        override fun matches(address: IpAddress): Boolean =
            when (this.address) {
                is IpAddress.V4 if address is IpAddress.V4 ->
                    prefixLength == 0 ||
                        (this.address.bits xor address.bits) shr (32 - prefixLength) == 0u

                is IpAddress.V6 if address is IpAddress.V6 ->
                    when {
                        prefixLength == 0 -> true
                        prefixLength < 64 ->
                            (this.address.high xor address.high) shr (64 - prefixLength) == 0uL

                        prefixLength == 64 -> this.address.high == address.high
                        else ->
                            this.address.high == address.high &&
                                (this.address.low xor address.low) shr (128 - prefixLength) == 0uL
                    }

                else -> false
            }
    }

    /** An inclusive range of addresses of the same IP version. */
    @Serializable
    data class Range(
        override val query: String,
        val start: IpAddress,
        val end: IpAddress,
    ) : NotBlank {
        init {
            require(compareAddresses(start, end)?.let { it <= 0 } == true)
        }

        override fun matches(address: IpAddress): Boolean =
            compareAddresses(start, address)?.let { it <= 0 } == true &&
                compareAddresses(address, end)?.let { it <= 0 } == true
    }
}

internal fun compareAddresses(left: IpAddress, right: IpAddress): Int? =
    when (left) {
        is IpAddress.V4 if right is IpAddress.V4 -> left.bits.compareTo(right.bits)
        is IpAddress.V6 if right is IpAddress.V6 ->
            left.high.compareTo(right.high).takeIf { it != 0 } ?: left.low.compareTo(right.low)
        else -> null
    }
