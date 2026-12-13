package com.maksimowiczm.findmyip.core.notifications.infrastructure

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.maksimowiczm.core.preferences.datastore.UserPreferencesDataStoreProvider
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.notifications.domain.NotificationsPreferences
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import kotlinx.serialization.json.Json

class NotificationsPreferencesProvider(dataStore: DataStore<Preferences>) :
    UserPreferencesDataStoreProvider<NotificationsPreferences>(dataStore) {
    override val key: String = NotificationsPreferences::class.qualifiedName!!

    override fun Preferences.map(): NotificationsPreferences =
        if (this[enabledKey] == true) {
            NotificationsPreferences.Enabled(
                transports =
                    Json.decodeFromString<List<Transport>>(
                        requireNotNull(this[transports]) { "Missing notification transports" },
                    ),
                providers =
                    Json.decodeFromString<List<ProviderId>>(
                        requireNotNull(this[providers]) { "Missing notification providers" },
                    ),
            )
        } else {
            NotificationsPreferences.Disabled
        }

    override fun MutablePreferences.apply(value: NotificationsPreferences) {
        when (value) {
            NotificationsPreferences.Disabled -> {
                this[enabledKey] = false
                remove(transports)
                remove(providers)
            }

            is NotificationsPreferences.Enabled -> {
                this[enabledKey] = true
                this[transports] = Json.encodeToString(value.transports)
                this[providers] = Json.encodeToString(value.providers)
            }
        }
    }

    companion object {
        val enabledKey = booleanPreferencesKey("notifications:enabled")
        val transports = stringPreferencesKey("notifications:transports")
        val providers = stringPreferencesKey("notifications:providers")
    }
}
