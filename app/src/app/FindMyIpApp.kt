package com.maksimowiczm.findmyip.app

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.maksimowiczm.core.compose.navigation.rememberPredictiveBackRoundedCornersDecorator
import com.maksimowiczm.core.compose.utility.DateFormatter
import com.maksimowiczm.core.compose.utility.LocalDateFormatter
import com.maksimowiczm.findmyip.app.FindMyIpNavKey.AddProvider
import com.maksimowiczm.findmyip.app.FindMyIpNavKey.Home
import com.maksimowiczm.findmyip.app.FindMyIpNavKey.ProviderList
import com.maksimowiczm.findmyip.app.FindMyIpNavKey.Settings
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.config.LocalFindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.features.home.HomeScreen
import com.maksimowiczm.findmyip.features.provider.add.AddProviderScreen
import com.maksimowiczm.findmyip.features.provider.list.ProviderListScreen
import com.maksimowiczm.findmyip.features.settings.SettingsScreen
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
                        rememberPredictiveBackRoundedCornersDecorator(),
                    ),
                entryProvider =
                    entryProvider {
                        entry<Home> {
                            HomeScreen(
                                onSettings = { backStack.add(Settings) },
                            )
                        }
                        entry<Settings> {
                            SettingsScreen(
                                onBack = {
                                    if (backStack.lastOrNull() is Settings)
                                        backStack.removeLastOrNull()
                                },
                                onProvider = {
                                    backStack.add(ProviderList)
                                },
                            )
                        }
                        entry<ProviderList> {
                            ProviderListScreen(
                                onBack = {
                                    if (backStack.lastOrNull() is ProviderList)
                                        backStack.removeLastOrNull()
                                },
                                onAddProvider = {
                                    backStack.add(AddProvider)
                                },
                            )
                        }
                        entry<AddProvider> {
                            AddProviderScreen(
                                onBack = {
                                    if (backStack.lastOrNull() is AddProvider)
                                        backStack.removeLastOrNull()
                                },
                                onAdd = {
                                    if (backStack.lastOrNull() is AddProvider)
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

    @Serializable data object ProviderList : FindMyIpNavKey

    @Serializable data object AddProvider : FindMyIpNavKey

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
