package com.maksimowiczm.findmyip.core.connection.infrastrcture

import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionTypeObserver
import kotlinx.coroutines.flow.Flow

internal expect class PlatformConnectionTypeObserver : ConnectionTypeObserver {
    override fun observe(): Flow<ConnectionType>
}
