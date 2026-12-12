package com.maksimowiczm.findmyip.core.provider.infrastructure

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.toIpAddress
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategy
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive

internal class JsonStrategyExecutor(val client: HttpClient) {
    suspend fun execute(strategy: ProviderStrategy.Json): IpAddress {
        val responseText = client.get(strategy.url).bodyAsText()
        val response = Json.parseToJsonElement(responseText)
        val value = strategy.jsonPath.evaluate(response)
        require(value is JsonPrimitive && value.isString) {
            "JSON path must select a string at ${strategy.url}"
        }
        return value.content.toIpAddress()
    }
}
