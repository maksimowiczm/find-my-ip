package com.maksimowiczm.findmyip.core.provider.infrastrcture

import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategy
import com.maksimowiczm.findmyip.core.provider.domain.ProviderStrategyExecutor

internal class StrategyOrchestrator(
    private val plainText: PlainTextStrategyExecutor,
) : ProviderStrategyExecutor {
    override suspend fun execute(strategy: ProviderStrategy): IpAddress =
        when (strategy) {
            is ProviderStrategy.PlainText -> plainText.execute(strategy)
        }
}
