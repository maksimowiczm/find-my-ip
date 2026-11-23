package com.maksimowiczm.findmyip.core.domain

fun interface ProviderStrategyExecutor {
    suspend fun execute(strategy: ProviderStrategy): IpAddress
}
