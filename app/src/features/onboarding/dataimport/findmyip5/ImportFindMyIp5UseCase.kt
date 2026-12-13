package com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip5

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import com.maksimowiczm.core.sqlite.count
import com.maksimowiczm.core.sqlite.query
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.common.domain.toIpAddress
import com.maksimowiczm.findmyip.core.connection.application.ConnectionRecordService
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordCommand
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionRecordId
import com.maksimowiczm.findmyip.core.provider.application.ProviderService
import com.maksimowiczm.findmyip.core.provider.domain.PredefinedProviders
import com.maksimowiczm.findmyip.core.provider.domain.PredefinedProviders.toSeedCommand
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.path
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ImportFindMyIp5UseCase(
    private val connectionRecordService: ConnectionRecordService,
    private val providerService: ProviderService,
) {
    fun import(path: String): Flow<Float> = flow {
        emit(0.10f)
        val file = PlatformFile(path)

        file.verifyFindMyIp5Hash()
        emit(0.15f)

        seedIpifyProviders()

        BundledSQLiteDriver().open(file.path, SQLITE_OPEN_READONLY).use { connection ->
            val totalCount = connection.countAddressHistoryTable()
            if (totalCount == 0) {
                emit(1.0f)
                return@flow
            }

            var importedCount = 0
            val addressRows = connection.queryAddressHistoryTable()
            for (row in addressRows) {
                val ipAddress = runCatching { row.address.toIpAddress() }.getOrNull() ?: continue
                val transports = parseNetworkType(row.networkType)
                val providerId =
                    when (row.addressVersion) {
                        4 -> PredefinedProviders.ipifyV4.id
                        6 -> PredefinedProviders.ipifyV6.id
                        else ->
                            if (ipAddress is IpAddress.V4) PredefinedProviders.ipifyV4.id
                            else PredefinedProviders.ipifyV6.id
                    }
                val timestamp = Instant.fromEpochSeconds(row.epochSeconds)

                val recordId = ConnectionRecordId()
                connectionRecordService.handle(
                    id = recordId,
                    command =
                        ConnectionRecordCommand.ImportFindMyIp5(
                            id = recordId,
                            ipAddress = ipAddress,
                            transport = transports,
                            providerId = providerId,
                            timestamp = timestamp,
                        ),
                )

                importedCount++
                val progress = 0.15f + 0.85f * (importedCount.toFloat() / totalCount.toFloat())
                emit(progress.coerceIn(0.15f, 1.0f))
            }
        }

        emit(1.0f)
    }

    private suspend fun seedIpifyProviders() {
        providerService.handle(
            PredefinedProviders.ipifyV4.id,
            PredefinedProviders.ipifyV4.toSeedCommand(),
        )
        providerService.handle(
            PredefinedProviders.ipifyV6.id,
            PredefinedProviders.ipifyV6.toSeedCommand(),
        )
    }
}

private data class FindMyIp5AddressRow(
    val id: Long,
    val address: String,
    val addressVersion: Int,
    val networkType: String,
    val epochSeconds: Long,
)

private fun SQLiteConnection.queryAddressHistoryTable(): Sequence<FindMyIp5AddressRow> =
    query(
        tableName = "AddressHistory",
        sql =
            "SELECT id, address, addressVersion, networkType, epochSeconds FROM AddressHistory ORDER BY epochSeconds ASC",
        rowIdentifier = { long("id").toString() },
    ) {
        FindMyIp5AddressRow(
            id = long("id"),
            address = text("address"),
            addressVersion = int("addressVersion"),
            networkType = text("networkType"),
            epochSeconds = long("epochSeconds"),
        )
    }

private fun SQLiteConnection.countAddressHistoryTable(): Int =
    count("AddressHistory", "SELECT COUNT(*) FROM AddressHistory")

internal fun parseNetworkType(networkType: String): Transport =
    when (networkType) {
        "wifi" -> Transport.Wifi
        "cellular" -> Transport.Cellular
        "vpn" -> Transport.Vpn
        else -> error("Unknown network type: $networkType")
    }
