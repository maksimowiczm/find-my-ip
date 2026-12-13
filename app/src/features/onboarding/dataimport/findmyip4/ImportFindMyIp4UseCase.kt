package com.maksimowiczm.findmyip.features.onboarding.dataimport.findmyip4

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.driver.bundled.SQLITE_OPEN_READONLY
import com.maksimowiczm.core.sqlite.count
import com.maksimowiczm.core.sqlite.query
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

class ImportFindMyIp4UseCase(
    private val connectionRecordService: ConnectionRecordService,
    private val providerService: ProviderService,
) {
    fun import(path: String): Flow<Float> = flow {
        emit(0.10f)
        val file = PlatformFile(path)

        file.verifyFindMyIp4Hash()
        emit(0.15f)

        seedIpifyProviders()

        BundledSQLiteDriver().open(file.path, SQLITE_OPEN_READONLY).use { connection ->
            val totalCount = connection.countAddressTable()
            if (totalCount == 0) {
                emit(1.0f)
                return@flow
            }

            var importedCount = 0
            val addressRows = connection.queryAddressTable()
            for (row in addressRows) {
                val ipAddress = runCatching { row.ip.toIpAddress() }.getOrNull() ?: continue
                val transports = parseNetworkType(row.networkType)
                val providerId =
                    if (row.internetProtocol == 0) PredefinedProviders.ipifyV4.id
                    else PredefinedProviders.ipifyV6.id
                val timestamp = Instant.fromEpochMilliseconds(row.epochMillis)

                val recordId = ConnectionRecordId()
                connectionRecordService.handle(
                    id = recordId,
                    command =
                        ConnectionRecordCommand.ImportFindMyIp4(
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

private data class FindMyIp4AddressRow(
    val id: Long,
    val ip: String,
    val internetProtocol: Int,
    val networkType: String,
    val epochMillis: Long,
)

private fun SQLiteConnection.queryAddressTable(): Sequence<FindMyIp4AddressRow> =
    query(
        tableName = "Address",
        sql =
            "SELECT Id, Ip, InternetProtocol, NetworkType, EpochMillis FROM Address ORDER BY EpochMillis ASC",
        rowIdentifier = { long("Id").toString() },
    ) {
        FindMyIp4AddressRow(
            id = long("Id"),
            ip = text("Ip"),
            internetProtocol = int("InternetProtocol"),
            networkType = text("NetworkType"),
            epochMillis = long("EpochMillis"),
        )
    }

private fun SQLiteConnection.countAddressTable(): Int =
    count("Address", "SELECT COUNT(*) FROM Address")

internal fun parseNetworkType(networkType: String): Transport =
    when (networkType) {
        "wifi" -> Transport.Wifi
        "cellular" -> Transport.Cellular
        "vpn" -> Transport.Vpn
        else -> error("Unknown network type: $networkType")
    }
