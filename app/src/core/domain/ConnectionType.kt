package com.maksimowiczm.findmyip.core.domain

import kotlinx.serialization.Serializable

@Serializable
enum class ConnectionType {
    Ethernet,
    Wifi,
    Cellular,
}
