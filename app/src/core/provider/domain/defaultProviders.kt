package com.maksimowiczm.findmyip.core.provider.domain

import com.maksimowiczm.findmyip.core.common.domain.JsonPath
import kotlin.uuid.Uuid

val defaultProviders
    get() =
        arrayOf(
            ProviderCommand.Seed(
                id = ProviderId(Uuid.parse("00000000-0000-0000-0000-000000000001")),
                name = "ipify IPv4",
                strategy =
                    ProviderStrategy.Json(
                        url = "https://api.ipify.org?format=json",
                        jsonPath = JsonPath(JsonPath.Segment.Key("ip")),
                    ),
            ),
            ProviderCommand.Seed(
                id = ProviderId(Uuid.parse("00000000-0000-0000-0000-000000000002")),
                name = "ipify IPv6",
                strategy = ProviderStrategy.PlainText("https://api6.ipify.org"),
            ),
        )
