package com.maksimowiczm.findmyip.core.infrastructure

import com.maksimowiczm.findmyip.core.domain.IpAddress
import com.maksimowiczm.findmyip.core.domain.ProviderStrategy
import com.maksimowiczm.findmyip.core.domain.ProviderStrategyExecutor

internal class StrategyOrchestrator(
    private val plainText: PlainTextStrategyExecutor,
) : ProviderStrategyExecutor {
    override suspend fun execute(strategy: ProviderStrategy): IpAddress =
        when (strategy) {
            is ProviderStrategy.PlainText -> plainText.execute(strategy)
        }
}
