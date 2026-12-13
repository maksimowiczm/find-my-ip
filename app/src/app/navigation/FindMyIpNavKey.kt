package com.maksimowiczm.findmyip.app.navigation

import androidx.compose.runtime.*
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
internal expect sealed interface FindMyIpNavKey : NavKey {
    companion object
}

@Suppress("UNCHECKED_CAST")
@OptIn(ExperimentalSerializationApi::class)
@Composable
internal fun FindMyIpNavKey.Companion.rememberNavBackStack(
    vararg keys: FindMyIpNavKey = arrayOf(Home),
) =
    androidx.navigation3.runtime.rememberNavBackStack(
        remember {
            SavedStateConfiguration {
                serializersModule = SerializersModule {
                    polymorphic(NavKey::class) {
                        subclassesOfSealed<FindMyIpNavKey>()
                    }
                }
            }
        },
        *keys,
    ) as NavBackStack<FindMyIpNavKey>

@Serializable internal data object Home : FindMyIpNavKey

@Serializable internal data object Settings : FindMyIpNavKey

@Serializable internal data object ProviderList : FindMyIpNavKey

@Serializable internal data object AddProvider : FindMyIpNavKey
