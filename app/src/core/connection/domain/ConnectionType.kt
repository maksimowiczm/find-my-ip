package com.maksimowiczm.findmyip.core.connection.domain

import kotlinx.serialization.Serializable

@Serializable
enum class ConnectionType {
    Wifi,
    Cellular,
    Ethernet,
}
