package com.maksimowiczm.findmyip.features.home

import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.common.domain.toIpAddress
import com.maksimowiczm.findmyip.core.provider.domain.PredefinedProviders
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

internal object HomePreviewData {
    private val now = Clock.System.now()
    private val ipv4 = PredefinedProviders.ipifyV4
    private val ipv6 = PredefinedProviders.ipifyV6

    val providers =
        listOf(
            ProviderOption(ipv4.id, ipv4.name),
            ProviderOption(ipv6.id, ipv6.name),
        )

    val current =
        listOf(
            CurrentIpAddressEntry.Success(
                uniqueId = "current-ipv4",
                provider = ipv4.name,
                timestamp = now.toLocalDateTime(TimeZone.currentSystemDefault()),
                address = "142.250.203.142".toIpAddress(),
                transports = listOf(Transport.Wifi),
            ),
            CurrentIpAddressEntry.Success(
                uniqueId = "current-ipv6",
                provider = ipv6.name,
                timestamp = now.toLocalDateTime(TimeZone.currentSystemDefault()),
                address = "2a00:1450:401b:80d::200e".toIpAddress(),
                transports = listOf(Transport.Wifi),
            ),
        )

    val history =
        listOf(
            IpAddressEntry(
                uniqueId = "history-1",
                provider = ipv4.name,
                timestamp =
                    now.minus(1.hours + 3.minutes + 1.seconds)
                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                address = "140.82.121.4".toIpAddress(),
                transports = listOf(Transport.Wifi),
            ),
            IpAddressEntry(
                uniqueId = "history-2",
                provider = ipv6.name,
                timestamp =
                    now.minus(1.hours + 3.minutes + 2.seconds)
                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                address = "2a00:1450:401b:80d::200e".toIpAddress(),
                transports = listOf(Transport.Wifi, Transport.Vpn),
            ),
            IpAddressEntry(
                uniqueId = "history-3",
                provider = ipv4.name,
                timestamp =
                    now.minus(3.hours + 32.minutes + 21.seconds)
                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                address = "140.82.121.3".toIpAddress(),
                transports = listOf(Transport.Cellular),
            ),
            IpAddressEntry(
                uniqueId = "history-4",
                provider = ipv4.name,
                timestamp =
                    now.minus(3.hours + 32.minutes + 21.seconds)
                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                address = "2606:4700:4400::6812:202f".toIpAddress(),
                transports = listOf(Transport.Wifi),
            ),
        )
}
