package com.maksimowiczm.findmyip.core.provider.infrastructure

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.toIpAddress
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategy
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

internal class PlainTextStrategyExecutor(val client: HttpClient) {
    suspend fun execute(strategy: ProviderStrategy.PlainText): IpAddress =
        client.get(strategy.url).bodyAsText().toIpAddress()
}
