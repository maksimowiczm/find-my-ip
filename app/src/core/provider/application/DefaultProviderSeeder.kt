package com.maksimowiczm.findmyip.core.provider.application

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.findmyip.core.analytics.domain.FirstAppLaunchRecordedEvent
import com.maksimowiczm.findmyip.core.provider.domain.defaultProviders

internal class DefaultProviderSeeder(private val providerService: ProviderService) : EventHandler {
    override suspend fun handle(event: DomainEvent) {
        if (event is FirstAppLaunchRecordedEvent) {
            defaultProviders.forEach { provider ->
                providerService.handle(provider.id, provider)
            }
        }
    }
}
