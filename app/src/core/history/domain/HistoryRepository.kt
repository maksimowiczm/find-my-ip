package com.maksimowiczm.findmyip.core.history.domain

import androidx.paging.PagingData
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeRecent(limitPerProvider: Int): Flow<List<AddressHistory>>

    fun search(
        query: SearchQuery,
        start: Instant?,
        endExclusive: Instant?,
        transportsAny: Set<Transport>,
        transportsAll: Set<Transport>,
        providerIds: Set<ProviderId>,
    ): Flow<PagingData<AddressHistory>>

    suspend fun <T> withWriteTransaction(block: suspend HistoryWriteScope.() -> T): T
}
