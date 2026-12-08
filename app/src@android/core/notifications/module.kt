package com.maksimowiczm.findmyip.core.notifications

import com.maksimowiczm.core.event.EventHandler
import com.maksimowiczm.core.preferences.UserPreferenceProvider
import com.maksimowiczm.findmyip.core.notifications.application.AddressChangedNotifier
import com.maksimowiczm.findmyip.core.notifications.domain.NotificationService
import com.maksimowiczm.findmyip.core.notifications.infrastructure.AndroidNotificationService
import com.maksimowiczm.findmyip.core.notifications.infrastructure.NotificationsPreferencesProvider
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

internal fun Module.notifications() {
    factory<NotificationsPreferencesProvider>().bind<UserPreferenceProvider<*>>()
    single<AddressChangedNotifier>().bind<EventHandler>()
    factory<AndroidNotificationService>().bind<NotificationService>()
}
