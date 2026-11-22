package com.maksimowiczm.findmyip.app.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalWideNavigationRail
import androidx.compose.material3.Scaffold
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import androidx.savedstate.serialization.SavedStateConfiguration
import com.maksimowiczm.findmyip.app.ui.home.HomeNavKey.Main
import com.maksimowiczm.findmyip.app.ui.home.HomeNavKey.Search
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons
import com.maksimowiczm.findmyip.app.ui.shared.icons.outlined.MenuOpen
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
internal fun HomeApp(onSettings: () -> Unit, modifier: Modifier = Modifier) {
    val motionScheme = MaterialTheme.motionScheme
    val scope = rememberCoroutineScope()

    val textFieldState = rememberTextFieldState()
    val railState = rememberWideNavigationRailState()
    val backStack = HomeNavKey.rememberNavBackStack()

    val isSearch by remember { derivedStateOf { backStack.lastOrNull() is Search } }
    val searchTransitionProgress = remember { Animatable(if (isSearch) 0f else 1f) }

    var uiState by remember {
        mutableStateOf(
            HomeUiState(
                current = emptyList(),
                recent = emptyList(),
                searchHistory = emptyList(),
                searchFilter =
                    SearchFilter(
                        connectionTypes = emptySet(),
                        dateRange = null,
                    ),
            ),
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            HomeTopBar(
                textFieldState = textFieldState,
                progress = { searchTransitionProgress.value },
                onSettings = onSettings,
                onMenu = { scope.launch { railState.expand() } },
                onSearchBar = { backStack.add(Search) },
                onBack = { backStack.removeLastOrNull() },
                onSearch = {},
            )
        },
    ) { contentPadding ->
        val entries =
            rememberDecoratedNavEntries(backStack) { key ->
                when (key) {
                    Main -> NavEntry(key) { HomeMainContent(uiState, contentPadding) }
                    Search ->
                        NavEntry(key) {
                            HomeSearchContent(
                                uiState = uiState,
                                contentPadding = contentPadding,
                                onSearch = {},
                                onFill = { textFieldState.setTextAndPlaceCursorAtEnd(it) },
                                onSearchFilter = {
                                    uiState = uiState.copy(searchFilter = it)
                                },
                            )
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
        )
    }
    ModalWideNavigationRail(
        header = {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(start = 24.dp),
            ) {
                IconButton(
                    onClick = { scope.launch { railState.collapse() } },
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MenuOpen,
                        contentDescription = "Close",
                    )
                }
            }
        },
        hideOnCollapse = true,
        expandedShape =
            MaterialTheme.shapes.large.copy(topStart = CornerSize(0), bottomStart = CornerSize(0)),
        state = railState,
        contentPadding =
            PaddingValues(
                top = 8.dp,
                bottom = WideNavigationRailDefaults.ContentPadding.calculateBottomPadding(),
            ),
    ) {}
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
