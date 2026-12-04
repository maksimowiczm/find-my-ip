package com.maksimowiczm.findmyip.core.common.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface Transport {
    @Serializable
    sealed interface Physical : Transport {
        companion object {
            val all: List<Physical> = listOf(Wifi, Cellular, Ethernet, Bluetooth)
        }
    }

    @Serializable @SerialName("wifi") data object Wifi : Physical

    @Serializable @SerialName("cellular") data object Cellular : Physical

    @Serializable @SerialName("ethernet") data object Ethernet : Physical

    @Serializable @SerialName("bluetooth") data object Bluetooth : Physical

    @Serializable @SerialName("vpn") data object Vpn : Transport

    @Serializable @SerialName("other") data object Other : Transport

    companion object {
        val all: List<Transport> = listOf(Wifi, Cellular, Ethernet, Bluetooth, Vpn, Other)
    }
}

val Iterable<Transport>.physical: Transport.Physical
    get() = filterIsInstance<Transport.Physical>().first()
