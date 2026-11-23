package com.maksimowiczm.findmyip.app.ui

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.maksimowiczm.findmyip.app.FindMyIpConfig
import com.maksimowiczm.findmyip.app.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.app.ui.FindMyIpNavKey.Home
import com.maksimowiczm.findmyip.app.ui.FindMyIpNavKey.Settings
import com.maksimowiczm.findmyip.app.ui.home.HomeApp
import com.maksimowiczm.findmyip.app.ui.settings.SettingsApp
import com.maksimowiczm.findmyip.app.ui.shared.utility.DateFormatter
import com.maksimowiczm.findmyip.app.ui.shared.utility.LocalDateFormatter
import com.maksimowiczm.findmyip.app.ui.shared.utility.LocalFindMyIpConfig
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@DevelopmentEntryPoint
fun FindMyIpApp(
    config: FindMyIpConfig,
    dateFormatter: DateFormatter,
) {
    val backStack = FindMyIpNavKey.rememberNavBackStack(Home)

    CompositionLocalProvider(
        LocalFindMyIpConfig provides config,
        LocalDateFormatter provides dateFormatter,
    ) {
        FindMyIpTheme {
            NavDisplay(
                backStack = backStack,
                entryDecorators =
                    listOf(
                        rememberSaveableStateHolderNavEntryDecorator(),
                        rememberViewModelStoreNavEntryDecorator(),
                    ),
                entryProvider =
                    entryProvider {
                        entry<Home> {
                            HomeApp(
                                onSettings = { backStack.add(Settings) },
                            )
                        }
                        entry<Settings> {
                            SettingsApp(
                                onBack = {
                                    if (backStack.lastOrNull() is Settings)
                                        backStack.removeLastOrNull()
                                },
                            )
                        }
                    },
            )
        }
    }
}

@Serializable
private sealed interface FindMyIpNavKey : NavKey {
    @Serializable data object Home : FindMyIpNavKey

    @Serializable data object Settings : FindMyIpNavKey

    companion object {
        @OptIn(ExperimentalSerializationApi::class)
        @Composable
        fun rememberNavBackStack(vararg keys: FindMyIpNavKey = arrayOf(Home)) =
            rememberNavBackStack(
                configuration =
                    remember {
                        SavedStateConfiguration {
                            serializersModule = SerializersModule {
                                polymorphic(NavKey::class) { subclassesOfSealed<FindMyIpNavKey>() }
                            }
                        }
                    },
                *keys,
            )
    }
}
