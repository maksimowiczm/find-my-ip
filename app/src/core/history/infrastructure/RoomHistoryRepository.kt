package com.maksimowiczm.findmyip.core.history.infrastructure

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.filter
import androidx.paging.map
import com.maksimowiczm.core.room.RoomJson.Companion.asRoomJson
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.history.domain.AddressHistory
import com.maksimowiczm.findmyip.core.history.domain.AddressHistoryId
import com.maksimowiczm.findmyip.core.history.domain.HistoryRepository
import com.maksimowiczm.findmyip.core.history.domain.HistoryWriteScope
import com.maksimowiczm.findmyip.core.history.domain.SearchQuery
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlin.text.iterator
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomHistoryRepository(
    private val dao: AddressHistoryDao,
) : HistoryRepository {
    override fun observeRecent(limitPerProvider: Int): Flow<List<AddressHistory>> =
        dao.observeRecent(limitPerProvider).map { entries ->
            entries.map(AddressHistoryEntity::toAddressHistory)
        }

    override fun search(
        query: SearchQuery,
        start: Instant?,
        endExclusive: Instant?,
        transportsAny: Set<Transport>,
        transportsAll: Set<Transport>,
        providerIds: Set<ProviderId>,
    ): Flow<PagingData<AddressHistory>> =
        Pager(config = PagingConfig(pageSize = 50, enablePlaceholders = false)) {
                dao.search(
                    transportsAny = transportsAny,
                    transportsAll = transportsAll,
                    filterByProvider = providerIds.isNotEmpty(),
                    providerIds = providerIds.map { it.value },
                    startEpochMs = start?.toEpochMilliseconds(),
                    endExclusiveEpochMs = endExclusive?.toEpochMilliseconds(),
                    exactAddress = (query as? SearchQuery.Exact)?.address?.toString(),
                    addressPattern = query.toSqlAddressPattern(),
                )
            }
            .flow
            .map { entries ->
                entries
                    .filter { query.matches(it.ipAddress.value) }
                    .map(AddressHistoryEntity::toAddressHistory)
            }

    override suspend fun <T> withWriteTransaction(block: suspend HistoryWriteScope.() -> T): T =
        dao.withWriteTransaction {
            RoomHistoryWriteScope(dao).use {
                it.block()
            }
        }
}

private class RoomHistoryWriteScope(private val dao: AddressHistoryDao) :
    HistoryWriteScope, AutoCloseable {
    private var active = true

    override suspend fun getLatest(providerId: ProviderId): AddressHistory? {
        check(active) { "History write transaction has ended" }
        return dao.getLatest(providerId.value)?.toAddressHistory()
    }

    override suspend fun insert(addressHistory: AddressHistory): AddressHistoryId {
        check(active) { "History write transaction has ended" }
        val id =
            dao.insert(
                AddressHistoryEntity(
                    id = addressHistory.id.value,
                    providerId = addressHistory.providerId.value,
                    providerName = addressHistory.providerId.value.toString(),
                    timestampEpochMs = addressHistory.timestamp.toEpochMilliseconds(),
                    ipAddress = addressHistory.address.asRoomJson(),
                    canonicalAddress = addressHistory.address.toString(),
                    transports = addressHistory.transports,
                ),
            )
        return AddressHistoryId(id)
    }

    override fun close() {
        active = false
    }
}

private fun SearchQuery.toSqlAddressPattern(): String? {
    val text =
        when (this) {
            is SearchQuery.Prefix -> query.trim()
            is SearchQuery.Wildcard -> query.trim()
            else -> return null
        }
    if (text.any { it.code > 127 || it == '\u0000' }) return null

    return buildString {
        for (char in text) {
            when (char) {
                '*' if this@toSqlAddressPattern is SearchQuery.Wildcard -> append('%')
                '%',
                '_',
                '\\' -> {
                    append('\\')
                    append(char)
                }
                else -> append(char)
            }
        }
        if (this@toSqlAddressPattern is SearchQuery.Prefix) append('%')
    }
}

private fun AddressHistoryEntity.toAddressHistory() =
    AddressHistory(
        id = AddressHistoryId(id),
        timestamp = Instant.fromEpochMilliseconds(timestampEpochMs),
        address = ipAddress.value,
        transports = transports,
        providerId = ProviderId(providerId),
    )
