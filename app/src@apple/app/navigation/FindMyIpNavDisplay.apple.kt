package com.maksimowiczm.findmyip.app.navigation

import androidx.compose.runtime.*
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack

internal actual fun EntryProviderScope<FindMyIpNavKey>.platformEntries(
    backStack: NavBackStack<FindMyIpNavKey>,
) = Unit

@Composable
internal actual fun onNotifications(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)? = null

@Composable
internal actual fun onMonitoring(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)? = null

@Composable
internal actual fun onLanguage(backStack: NavBackStack<FindMyIpNavKey>): (() -> Unit)? = null
