package com.maksimowiczm.findmyip.core.history.domain

import androidx.paging.PagingData
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun search(
        query: SearchQuery = SearchQuery.Blank,
        start: Instant? = null,
        endExclusive: Instant? = null,
        transportsAny: Set<Transport> = emptySet(),
        transportsAll: Set<Transport> = emptySet(),
        providerIds: Set<ProviderId> = emptySet(),
    ): Flow<PagingData<AddressHistory>>

    suspend fun <T> withWriteTransaction(block: suspend HistoryWriteScope.() -> T): T
}
