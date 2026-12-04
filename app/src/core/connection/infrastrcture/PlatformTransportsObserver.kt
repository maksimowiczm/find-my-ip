package com.maksimowiczm.findmyip.core.connection.infrastrcture

import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import kotlinx.coroutines.flow.Flow

internal expect class PlatformTransportsObserver : TransportsObserver {
    override fun observe(): Flow<Set<Transport>>
}
