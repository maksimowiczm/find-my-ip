package com.maksimowiczm.findmyip.core.connection.infrastructure

import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import platform.Network.nw_interface_type_cellular
import platform.Network.nw_interface_type_wifi
import platform.Network.nw_interface_type_wired
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_cancel
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfied
import platform.Network.nw_path_uses_interface_type
import platform.darwin.DISPATCH_QUEUE_PRIORITY_DEFAULT
import platform.darwin.dispatch_get_global_queue

// TODO
internal actual class PlatformTransportsObserver : TransportsObserver {
    actual override fun observe(): Flow<Set<Transport>> = callbackFlow {
        val monitor = requireNotNull(nw_path_monitor_create())
        nw_path_monitor_set_queue(
            monitor,
            dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_DEFAULT.toLong(), 0u),
        )
        nw_path_monitor_set_update_handler(monitor) { path ->
            if (path != null && nw_path_get_status(path) == nw_path_status_satisfied) {
                val transports = mutableSetOf<Transport>()
                if (nw_path_uses_interface_type(path, nw_interface_type_wired)) {
                    transports.add(Transport.Ethernet)
                }
                if (nw_path_uses_interface_type(path, nw_interface_type_wifi)) {
                    transports.add(Transport.Wifi)
                }
                if (nw_path_uses_interface_type(path, nw_interface_type_cellular)) {
                    transports.add(Transport.Cellular)
                }
                if (transports.isEmpty()) {
                    transports.add(Transport.Other)
                }
                trySend(transports)
            }
        }
        nw_path_monitor_start(monitor)
        awaitClose { nw_path_monitor_cancel(monitor) }
    }
        .distinctUntilChanged()
}
