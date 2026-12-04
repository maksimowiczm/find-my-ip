package com.maksimowiczm.findmyip.app.room

import androidx.room3.ColumnTypeConverter
import com.maksimowiczm.findmyip.core.common.domain.Transport

internal object TransportsConverter {
    private val Transport.bit: Int
        get() =
            when (this) {
                Transport.Wifi -> 1 shl 0
                Transport.Cellular -> 1 shl 1
                Transport.Ethernet -> 1 shl 2
                Transport.Bluetooth -> 1 shl 3
                Transport.Vpn -> 1 shl 4
                Transport.Other -> 1 shl 5
            }

    @ColumnTypeConverter
    fun fromTransports(transports: Set<Transport>): Int =
        transports.fold(0) { mask, transport -> mask or transport.bit }

    @ColumnTypeConverter
    fun toTransports(mask: Int): Set<Transport> =
        Transport.all.filterTo(mutableSetOf()) { (mask and it.bit) != 0 }
}
