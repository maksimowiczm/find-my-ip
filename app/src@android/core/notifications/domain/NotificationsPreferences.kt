package com.maksimowiczm.findmyip.core.notifications.domain

import com.maksimowiczm.core.preferences.UserPreferences
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId

sealed interface NotificationsPreferences : UserPreferences {
    data object Disabled : NotificationsPreferences

    data class Enabled(
        val transports: List<Transport>,
        val providers: List<ProviderId>,
    ) : NotificationsPreferences
}
