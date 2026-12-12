package com.maksimowiczm.findmyip.core.notifications.application

import com.maksimowiczm.core.event.DomainEvent
import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.core.preferences.UserPreferencesRepository
import com.maksimowiczm.core.preferences.observe
import com.maksimowiczm.findmyip.core.history.domain.ProviderAddressChangedEvent
import com.maksimowiczm.findmyip.core.notifications.domain.Notification
import com.maksimowiczm.findmyip.core.notifications.domain.NotificationService
import com.maksimowiczm.findmyip.core.notifications.domain.NotificationsPreferences
import com.maksimowiczm.findmyip.core.provider.application.ProviderReadModel
import kotlinx.coroutines.flow.first

class AddressChangedNotifier(
    private val notificationService: NotificationService,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val providerReadModel: ProviderReadModel,
) : EventHandler {
    override suspend fun handle(event: DomainEvent) {
        if (event !is ProviderAddressChangedEvent) return

        val preferences = userPreferencesRepository.observe<NotificationsPreferences>().first()
        if (preferences !is NotificationsPreferences.Enabled) return
        if (event.providerId !in preferences.providers) return
        if (event.transports.none { it in preferences.transports }) return

        val provider =
            providerReadModel.observeAll().first().firstOrNull { it.id == event.providerId }
                ?: return

        val notification =
            Notification.AddressChanged(
                addressHistoryId = event.addressHistoryId,
                newAddress = event.address,
                providerName = provider.name,
            )

        notificationService.notify(notification)
    }
}
