package com.maksimowiczm.findmyip.core.history.domain

import androidx.paging.PagingData
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeRecent(limitPerProvider: Int): Flow<List<AddressHistory>>

    fun search(
        query: SearchQuery,
        start: Instant?,
        endExclusive: Instant?,
        connectionTypes: Set<ConnectionType>,
        providerIds: Set<ProviderId>,
    ): Flow<PagingData<AddressHistory>>

    suspend fun withWriteTransaction(block: suspend HistoryWriteScope.() -> Unit)
}
