package com.maksimowiczm.findmyip.core.common.domain

import kotlin.jvm.JvmInline
import kotlinx.serialization.Serializable

@Serializable
sealed interface IpAddress {
    @Serializable
    @JvmInline
    value class V4(val bits: UInt) : IpAddress {
        operator fun get(index: Int): UByte {
            require(index in 0..3)
            return (bits shr (24 - 8 * index)).toUByte()
        }

        override fun toString() = "${this[0]}.${this[1]}.${this[2]}.${this[3]}"
    }

    @Serializable
    value class V6(val high: ULong, val low: ULong) : IpAddress {
        private fun groups(): List<Int> =
            List(8) { i ->
                val word = if (i < 4) high else low
                ((word shr (48 - 16 * (i % 4))) and 0xFFFFu).toInt()
            }

        override fun toString(): String {
            val g = groups()
            var bestStart = -1
            var bestLen = 0
            var i = 0
            while (i < 8) {
                if (g[i] == 0) {
                    var j = i
                    while (j < 8 && g[j] == 0) j++
                    if (j - i > bestLen) {
                        bestStart = i
                        bestLen = j - i
                    }
                    i = j
                } else i++
            }
            if (bestLen < 2) return g.joinToString(":") { it.toString(16) }
            val head = g.subList(0, bestStart).joinToString(":") { it.toString(16) }
            val tail = g.subList(bestStart + bestLen, 8).joinToString(":") { it.toString(16) }
            return "$head::$tail"
        }
    }
}
