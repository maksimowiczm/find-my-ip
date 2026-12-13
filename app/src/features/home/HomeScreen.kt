package com.maksimowiczm.findmyip.features.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import androidx.compose.ui.tooling.preview.Preview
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
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.features.home.HomeNavKey.Main
import com.maksimowiczm.findmyip.features.home.HomeNavKey.Search
import com.maksimowiczm.findmyip.resources.*
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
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
        history = viewModel.history,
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
    history: Flow<PagingData<IpAddressEntry>>,
    searchResults: Flow<PagingData<IpAddressEntry>>,
    onSettings: () -> Unit,
    onSearchFilter: (SearchFilter) -> Unit,
    onSearch: (String?) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    backStack: NavBackStack<HomeNavKey> = HomeNavKey.rememberNavBackStack(),
) {
    val motionScheme = MaterialTheme.motionScheme
    val scope = rememberCoroutineScope()

    val textFieldState = rememberTextFieldState()
    val railState = rememberWideNavigationRailState()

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

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text }
            .collectLatest {
                onSearch(it.toString())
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
                                    history = history,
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
                                    hasSearchInput = textFieldState.text.isNotEmpty(),
                                    contentPadding = contentPadding.add(bottom = 8.dp),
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
        onPhysicalTransportSelected = {
            onSearchFilter(
                uiState.searchFilter.copy(
                    transportsAny = setOf(it),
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

@Preview
@Composable
internal fun HomeScreenPreview() {
    FindMyIpTheme {
        HomeScreen(
            uiState =
                HomeUiState(
                    current = HomePreviewData.current,
                    providers = HomePreviewData.providers,
                    searchFilter = SearchFilter(),
                    isRefreshing = false,
                ),
            history = flowOf(PagingData.from(HomePreviewData.history)),
            searchResults = flowOf(PagingData.empty()),
            onSettings = {},
            onSearchFilter = {},
            onSearch = {},
            onRefresh = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview
@Composable
internal fun HomeScreenSearchPreview() {
    val now = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    val searchFilter = remember {
        SearchFilter(
            dateRange = DateRange(now, now),
            transportsAny = setOf(Transport.Wifi, Transport.Cellular),
        )
    }
    val results = remember {
        HomePreviewData.history
            .filter { it.transports.any { t -> t is Transport.Wifi || t is Transport.Cellular } }
            .map { entry -> entry.copy(timestamp = LocalDateTime(now, entry.timestamp.time)) }
            .sortedBy { it.timestamp }
    }

    FindMyIpTheme {
        HomeScreen(
            uiState =
                HomeUiState(
                    current = emptyList(),
                    providers = HomePreviewData.providers,
                    searchFilter = searchFilter,
                    isRefreshing = false,
                ),
            history = flowOf(PagingData.empty()),
            searchResults = flowOf(PagingData.from(results)),
            onSettings = {},
            onSearchFilter = {},
            onSearch = {},
            onRefresh = {},
            modifier = Modifier.fillMaxSize(),
            backStack = HomeNavKey.rememberNavBackStack(Search),
        )
    }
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
