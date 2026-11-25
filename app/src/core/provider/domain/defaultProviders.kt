package com.maksimowiczm.findmyip.core.provider.domain

import kotlin.uuid.Uuid

val defaultProviders
    get() =
        arrayOf(
            ProviderCommand.Seed(
                id = ProviderId(Uuid.parse("00000000-0000-0000-0000-000000000001")),
                name = "ipify IPv4",
                strategy = ProviderStrategy.PlainText("https://api.ipify.org"),
            ),
            ProviderCommand.Seed(
                id = ProviderId(Uuid.parse("00000000-0000-0000-0000-000000000002")),
                name = "ipify IPv6",
                strategy = ProviderStrategy.PlainText("https://api6.ipify.org"),
            ),
        )
