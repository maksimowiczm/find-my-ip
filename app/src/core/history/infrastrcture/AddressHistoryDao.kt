package com.maksimowiczm.findmyip.core.history.infrastrcture

import androidx.paging.PagingSource
import androidx.room3.*
import androidx.room3.paging.PagingSourceDaoReturnTypeConverter
import com.maksimowiczm.findmyip.core.common.domain.Transport
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow

@Dao
@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)
interface AddressHistoryDao {
    @RewriteQueriesToDropUnusedColumns
    @Query(
        """
        SELECT * FROM (
            SELECT *, ROW_NUMBER() OVER (
                PARTITION BY providerId
                ORDER BY timestampEpochMs DESC, sqliteId DESC
            ) AS rn
            FROM AddressHistory
        )
        WHERE rn <= :limitPerProvider
        ORDER BY timestampEpochMs DESC, sqliteId DESC
        """,
    )
    fun observeRecent(limitPerProvider: Int): Flow<List<AddressHistoryEntity>>

    @Query(
        """
        SELECT *
        FROM AddressHistory
        WHERE (:transportsAny = 0 OR (transports & :transportsAny) != 0)
          AND (transports & :transportsAll) = :transportsAll
          AND (:filterByProvider = 0 OR providerId IN (:providerIds))
          AND (:startEpochMs IS NULL OR timestampEpochMs >= :startEpochMs)
          AND (:endExclusiveEpochMs IS NULL OR timestampEpochMs < :endExclusiveEpochMs)
          AND (:exactAddress IS NULL OR canonicalAddress = :exactAddress)
          AND (:addressPattern IS NULL OR canonicalAddress LIKE :addressPattern ESCAPE '\')
        ORDER BY timestampEpochMs DESC, uuid DESC
        """,
    )
    fun search(
        transportsAny: Set<Transport>,
        transportsAll: Set<Transport>,
        filterByProvider: Boolean,
        providerIds: List<Uuid>,
        startEpochMs: Long?,
        endExclusiveEpochMs: Long?,
        exactAddress: String?,
        addressPattern: String?,
    ): PagingSource<Int, AddressHistoryEntity>

    @Insert suspend fun insert(entity: AddressHistoryEntity)

    @Query(
        """
        SELECT * FROM AddressHistory
        WHERE providerId = :providerId
        ORDER BY timestampEpochMs DESC, sqliteId DESC
        LIMIT 1
        """,
    )
    suspend fun getLatest(providerId: Uuid): AddressHistoryEntity?

    @Transaction
    suspend fun withWriteTransaction(block: suspend () -> Unit) {
        block()
    }
}
