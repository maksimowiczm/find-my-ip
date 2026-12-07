package com.maksimowiczm.findmyip.app.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.maksimowiczm.core.compose.navigation.rememberPredictiveBackRoundedCornersDecorator
import com.maksimowiczm.findmyip.features.home.HomeScreen
import com.maksimowiczm.findmyip.features.provider.add.AddProviderScreen
import com.maksimowiczm.findmyip.features.provider.list.ProviderListScreen
import com.maksimowiczm.findmyip.features.settings.SettingsScreen

@Composable
internal fun FindMyIpNavDisplay(
    modifier: Modifier = Modifier,
    backStack: NavBackStack<FindMyIpNavKey> = FindMyIpNavKey.rememberNavBackStack(Home),
) {
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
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
                            if (backStack.lastOrNull() is Settings) backStack.removeLastOrNull()
                        },
                        onProvider = {
                            backStack.add(ProviderList)
                        },
                        onNotifications = onNotifications(backStack),
                        onMonitoring = onMonitoring(backStack),
                        onLanguage = onLanguage(backStack),
                    )
                }
                entry<ProviderList> {
                    ProviderListScreen(
                        onBack = {
                            if (backStack.lastOrNull() is ProviderList) backStack.removeLastOrNull()
                        },
                        onAddProvider = {
                            backStack.add(AddProvider)
                        },
                    )
                }
                entry<AddProvider> {
                    AddProviderScreen(
                        onBack = {
                            if (backStack.lastOrNull() is AddProvider) backStack.removeLastOrNull()
                        },
                        onAdd = {
                            if (backStack.lastOrNull() is AddProvider) backStack.removeLastOrNull()
                        },
                    )
                }
                platformEntries(backStack)
            },
    )
}

internal expect fun EntryProviderScope<FindMyIpNavKey>.platformEntries(
    backStack: NavBackStack<FindMyIpNavKey>,
)

@Composable
internal expect fun onNotifications(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)?

@Composable internal expect fun onMonitoring(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)?

@Composable internal expect fun onLanguage(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)?
