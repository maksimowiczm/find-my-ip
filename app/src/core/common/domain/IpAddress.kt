package com.maksimowiczm.findmyip.core.common.domain

import kotlin.jvm.JvmInline
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.descriptors.element
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonEncoder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

@Serializable(with = IpAddressSerializer::class)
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

object IpAddressSerializer : KSerializer<IpAddress> {
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor("com.maksimowiczm.findmyip.core.common.domain.IpAddress") {
            element<String>("type")
        }

    override fun serialize(encoder: Encoder, value: IpAddress) {
        val jsonEncoder =
            encoder as? JsonEncoder ?: error("IpAddressSerializer only supports JSON serialization")

        val jsonObject =
            when (value) {
                is IpAddress.V4 ->
                    buildJsonObject {
                        put("type", "v4")
                        put("bits", value.bits.toLong())
                    }

                is IpAddress.V6 ->
                    buildJsonObject {
                        put("type", "v6")
                        put("high", value.high.toString())
                        put("low", value.low.toString())
                    }
            }
        jsonEncoder.encodeJsonElement(jsonObject)
    }

    override fun deserialize(decoder: Decoder): IpAddress {
        val jsonDecoder =
            decoder as? JsonDecoder
                ?: error("IpAddressSerializer only supports JSON deserialization")

        val jsonObject = jsonDecoder.decodeJsonElement().jsonObject
        val type =
            jsonObject["type"]?.jsonPrimitive?.content
                ?: error("Missing 'type' discriminator field in IpAddress JSON")

        return when (type) {
            "v4" -> {
                val bitsContent =
                    jsonObject["bits"]?.jsonPrimitive?.content
                        ?: error("Missing 'bits' field for IpAddress.V4")
                val bits =
                    bitsContent.toULongOrNull()?.toUInt()
                        ?: bitsContent.toLongOrNull()?.toUInt()
                        ?: error("Invalid 'bits' value for IpAddress.V4: $bitsContent")
                IpAddress.V4(bits)
            }

            "v6" -> {
                val highContent =
                    jsonObject["high"]?.jsonPrimitive?.content
                        ?: error("Missing 'high' field for IpAddress.V6")
                val lowContent =
                    jsonObject["low"]?.jsonPrimitive?.content
                        ?: error("Missing 'low' field for IpAddress.V6")
                val high =
                    highContent.toULongOrNull()
                        ?: highContent.toLongOrNull()?.toULong()
                        ?: error("Invalid 'high' value for IpAddress.V6: $highContent")
                val low =
                    lowContent.toULongOrNull()
                        ?: lowContent.toLongOrNull()?.toULong()
                        ?: error("Invalid 'low' value for IpAddress.V6: $lowContent")
                IpAddress.V6(high = high, low = low)
            }

            else -> error("Unknown IpAddress type discriminator: '$type'")
        }
    }
}
