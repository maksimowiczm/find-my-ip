package com.maksimowiczm.findmyip.core.connection.domain

import com.maksimowiczm.findmyip.core.common.domain.Transport
import kotlinx.coroutines.flow.Flow

fun interface TransportsObserver {
    fun observe(): Flow<Set<Transport>>
}
