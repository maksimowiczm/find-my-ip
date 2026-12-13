package com.maksimowiczm.findmyip.core.history.domain

import com.maksimowiczm.findmyip.core.provider.domain.ProviderId

interface HistoryWriteScope {
    suspend fun getLatest(providerId: ProviderId): AddressHistory?

    suspend fun insert(addressHistory: AddressHistory): AddressHistoryId
}
