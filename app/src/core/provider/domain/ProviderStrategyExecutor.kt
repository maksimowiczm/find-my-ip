package com.maksimowiczm.findmyip.core.provider.domain

import com.maksimowiczm.findmyip.core.common.domain.IpAddress

fun interface ProviderStrategyExecutor {
    suspend fun execute(strategy: ProviderStrategy): IpAddress
}
