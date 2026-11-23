package com.maksimowiczm.findmyip.core.infrastructure

import com.maksimowiczm.findmyip.core.domain.ConnectionType
import com.maksimowiczm.findmyip.core.domain.ConnectionTypeObserver
import kotlinx.coroutines.flow.Flow

internal expect class PlatformConnectionTypeObserver : ConnectionTypeObserver {
    override fun observe(): Flow<ConnectionType>
}
