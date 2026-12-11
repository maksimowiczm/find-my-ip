package com.maksimowiczm.findmyip.core.provider.domain

import kotlin.uuid.Uuid

object PredefinedProviders {
    val ipifyV4 by
        lazy(LazyThreadSafetyMode.NONE) {
            Provider(
                id = ProviderId(Uuid.parse("00000000-0000-0000-0000-000000000001")),
                name = "ipify IPv4",
                strategy = ProviderStrategy.PlainText("https://api.ipify.org"),
                isActive = true,
            )
        }

    val ipifyV6 by
        lazy(LazyThreadSafetyMode.NONE) {
            Provider(
                id = ProviderId(Uuid.parse("00000000-0000-0000-0000-000000000002")),
                name = "ipify IPv6",
                strategy = ProviderStrategy.PlainText("https://api6.ipify.org"),
                isActive = true,
            )
        }

    fun Provider.toSeedCommand() =
        ProviderCommand.Seed(
            id = id,
            name = name,
            strategy = strategy,
        )
}
