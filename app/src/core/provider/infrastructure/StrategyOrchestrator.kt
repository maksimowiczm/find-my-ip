package com.maksimowiczm.findmyip.core.provider.infrastructure

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategy
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategyExecutor

internal class StrategyOrchestrator(
    val plainText: PlainTextStrategyExecutor,
    val json: JsonStrategyExecutor,
) : ProviderStrategyExecutor {
    override suspend fun execute(strategy: ProviderStrategy): IpAddress =
        when (strategy) {
            is ProviderStrategy.PlainText -> plainText.execute(strategy)
            is ProviderStrategy.Json -> json.execute(strategy)
        }
}
