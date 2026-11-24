package com.maksimowiczm.findmyip.core.connection.domain

import kotlinx.coroutines.flow.Flow

fun interface ConnectionTypeObserver {
    fun observe(): Flow<ConnectionType>
}
