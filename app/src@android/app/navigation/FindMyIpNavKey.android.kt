package com.maksimowiczm.findmyip.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
internal actual sealed interface FindMyIpNavKey : NavKey {
    actual companion object
}

@Serializable internal data object Notifications : FindMyIpNavKey

@Serializable internal data object Monitoring : FindMyIpNavKey
