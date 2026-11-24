package com.maksimowiczm.findmyip.core.connection.infrastrcture

import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionTypeObserver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// TODO
internal actual class PlatformConnectionTypeObserver : ConnectionTypeObserver {
    actual override fun observe(): Flow<ConnectionType> = flowOf(ConnectionType.Ethernet)
}
