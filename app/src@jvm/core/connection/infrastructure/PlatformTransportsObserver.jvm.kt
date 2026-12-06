package com.maksimowiczm.findmyip.core.connection.infrastructure

import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.connection.domain.TransportsObserver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

// TODO
internal actual class PlatformTransportsObserver : TransportsObserver {
    actual override fun observe(): Flow<Set<Transport>> = flowOf(setOf(Transport.Ethernet))
}
