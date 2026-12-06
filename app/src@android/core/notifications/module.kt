package com.maksimowiczm.findmyip.core.notifications

import com.maksimowiczm.core.preferences.UserPreferenceProvider
import com.maksimowiczm.findmyip.core.notifications.infrastructure.NotificationsPreferencesProvider
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.plugin.module.dsl.factory

internal fun Module.notifications() {
    factory<NotificationsPreferencesProvider>().bind<UserPreferenceProvider<*>>()
}
