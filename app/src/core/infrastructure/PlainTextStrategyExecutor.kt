package com.maksimowiczm.findmyip.core.infrastructure

import com.maksimowiczm.findmyip.core.domain.IpAddress
import com.maksimowiczm.findmyip.core.domain.ProviderStrategy
import com.maksimowiczm.findmyip.core.domain.toV4Address
import com.maksimowiczm.findmyip.core.domain.toV6Address
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

internal class PlainTextStrategyExecutor(private val client: HttpClient) {
    suspend fun execute(strategy: ProviderStrategy.PlainText): IpAddress {
        val responseText = client.get(strategy.url).bodyAsText().trim()

        return if (responseText.contains(':')) responseText.toV6Address()
        else if (responseText.contains('.')) responseText.toV4Address()
        else error("Invalid IP address format: $responseText")
    }
}
