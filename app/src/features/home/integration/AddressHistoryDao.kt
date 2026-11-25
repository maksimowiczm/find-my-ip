package com.maksimowiczm.findmyip.features.home.integration

import androidx.room3.*
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import kotlinx.coroutines.flow.Flow

@Dao
interface AddressHistoryDao {
    @Query(
        """
        SELECT *
        FROM AddressHistory
        WHERE connectionType IN (:connectionTypes)
          AND (:startEpochMs IS NULL OR timestampEpochMs >= :startEpochMs)
          AND (:endExclusiveEpochMs IS NULL OR timestampEpochMs < :endExclusiveEpochMs)
        ORDER BY timestampEpochMs DESC, id DESC
        """,
    )
    fun observe(
        connectionTypes: List<ConnectionType>,
        startEpochMs: Long?,
        endExclusiveEpochMs: Long?,
    ): Flow<List<AddressHistoryEntity>>

    @Insert suspend fun insert(entity: AddressHistoryEntity)
}
