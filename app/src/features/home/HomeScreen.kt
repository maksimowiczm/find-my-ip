package com.maksimowiczm.findmyip.features.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.SceneInfo
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import androidx.paging.PagingData
import androidx.savedstate.serialization.SavedStateConfiguration
import com.maksimowiczm.core.compose.extensions.add
import com.maksimowiczm.core.compose.extensions.copyText
import com.maksimowiczm.core.compose.extensions.rememberShouldShowCopyFeedback
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.features.home.HomeNavKey.Main
import com.maksimowiczm.findmyip.features.home.HomeNavKey.Search
import com.maksimowiczm.findmyip.resources.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun HomeScreen(onSettings: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel: HomeViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        searchResults = viewModel.searchResults,
        onSettings = onSettings,
        onSearchFilter = viewModel::updateSearchFilter,
        onSearch = viewModel::updateSearchQuery,
        onRefresh = viewModel::refresh,
        modifier = modifier,
    )
}

@Composable
private fun HomeScreen(
    uiState: HomeUiState,
    searchResults: Flow<PagingData<IpAddressEntry>>,
    onSettings: () -> Unit,
    onSearchFilter: (SearchFilter) -> Unit,
    onSearch: (String?) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motionScheme = MaterialTheme.motionScheme
    val scope = rememberCoroutineScope()

    val textFieldState = rememberTextFieldState()
    val railState = rememberWideNavigationRailState()
    val backStack = HomeNavKey.rememberNavBackStack()

    val isSearch by remember { derivedStateOf { backStack.lastOrNull() is Search } }
    val searchTransitionProgress = remember { Animatable(if (isSearch) 0f else 1f) }

    val snackbarHostState = remember { SnackbarHostState() }
    val clipboard = LocalClipboard.current
    val showCopyFeedback = clipboard.rememberShouldShowCopyFeedback()
    val ipAddressText = stringResource(Res.string.headline_ip_address)
    val ipAddressCopiedMessage = stringResource(Res.string.message_ip_address_copied)
    val onCopyAddress: (IpAddress) -> Unit = { address ->
        scope.launch {
            clipboard.copyText(ipAddressText, address.toString())
            if (showCopyFeedback) {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(ipAddressCopiedMessage)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            val color = MaterialTheme.colorScheme.surface
            val brush =
                remember(color) {
                    Brush.verticalGradient(
                        0f to color.copy(alpha = .9f),
                        0.6f to color.copy(alpha = .8f),
                        0.7f to color.copy(alpha = .5f),
                        0.9f to color.copy(alpha = .2f),
                        1f to Color.Transparent,
                    )
                }
            Box(
                Modifier.drawBehind {
                    drawRect(brush = brush, size = Size(size.width, size.height))
                },
            ) {
                HomeTopBar(
                    textFieldState = textFieldState,
                    progress = { searchTransitionProgress.value },
                    onSettings = onSettings,
                    onMenu = { scope.launch { railState.expand() } },
                    onSearchBar = { backStack.add(Search) },
                    onBack = { backStack.removeLastOrNull() },
                    onSearch = onSearch,
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { contentPadding ->
        val uiState by rememberUpdatedState(uiState)

        val entries =
            rememberDecoratedNavEntries(backStack) { key ->
                when (key) {
                    Main ->
                        NavEntry(key) {
                            Surface {
                                HomeMainContent(
                                    uiState = uiState,
                                    onRefresh = onRefresh,
                                    onCopyAddress = onCopyAddress,
                                    contentPadding =
                                        contentPadding.add(horizontal = 16.dp, vertical = 8.dp),
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }

                    Search ->
                        NavEntry(key) {
                            Surface {
                                HomeSearchContent(
                                    uiState = uiState,
                                    searchResults = searchResults,
                                    contentPadding = contentPadding.add(bottom = 8.dp),
                                    onFill = { textFieldState.setTextAndPlaceCursorAtEnd(it) },
                                    onSearch = {
                                        textFieldState.setTextAndPlaceCursorAtEnd(it)
                                        onSearch(it)
                                    },
                                    onSearchFilter = onSearchFilter,
                                    onCopyAddress = onCopyAddress,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                }
            }

        val sceneState =
            rememberSceneState(
                entries = entries,
                sceneStrategies = listOf(SinglePaneSceneStrategy()),
                onBack = { backStack.removeLastOrNull() },
            )
        val navigationEventState =
            rememberNavigationEventState(
                currentInfo = SceneInfo(sceneState.currentScene),
                backInfo = sceneState.previousScenes.map(::SceneInfo),
            )
        NavigationBackHandler(
            state = navigationEventState,
            isBackEnabled = backStack.size > 1,
            onBackCompleted = { backStack.removeLastOrNull() },
        )
        LaunchedEffect(isSearch) {
            snapshotFlow {
                (navigationEventState.transitionState as? NavigationEventTransitionState.InProgress)
                    ?.latestEvent
                    ?.progress
            }
                .collectLatest { gesture ->
                    if (gesture != null) searchTransitionProgress.snapTo(gesture)
                    else
                        searchTransitionProgress.animateTo(
                            if (isSearch) 0f else 1f,
                            motionScheme.fastSpatialSpec(),
                        )
                }
        }
        NavDisplay(
            sceneState = sceneState,
            navigationEventState = navigationEventState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            popTransitionSpec = { fadeIn() togetherWith fadeOut() },
            predictivePopTransitionSpec = { fadeIn() togetherWith fadeOut() },
        )
    }
    HomeAppModalWideNavigationRail(
        railState = railState,
        providers = uiState.providers,
        onConnectionTypeClick = { connectionType ->
            onSearchFilter(
                uiState.searchFilter.copy(
                    connectionTypes = setOf(connectionType),
                ),
            )
            if (!isSearch) backStack.add(Search)
            scope.launch { railState.collapse() }
        },
        onProviderClick = { providerId ->
            onSearchFilter(
                uiState.searchFilter.copy(
                    providerIds = setOf(providerId),
                ),
            )
            if (!isSearch) backStack.add(Search)
            scope.launch { railState.collapse() }
        },
    )
}

@Serializable
private sealed interface HomeNavKey : NavKey {
    @Serializable data object Main : HomeNavKey

    @Serializable data object Search : HomeNavKey

    companion object {
        @Suppress("UNCHECKED_CAST")
        @OptIn(ExperimentalSerializationApi::class)
        @Composable
        fun rememberNavBackStack(
            vararg keys: HomeNavKey = arrayOf(Main),
        ): NavBackStack<HomeNavKey> =
            rememberNavBackStack(
                configuration =
                    remember {
                        SavedStateConfiguration {
                            serializersModule = SerializersModule {
                                polymorphic(NavKey::class) { subclassesOfSealed<HomeNavKey>() }
                            }
                        }
                    },
                *keys,
            )
                as NavBackStack<HomeNavKey>
    }
}
