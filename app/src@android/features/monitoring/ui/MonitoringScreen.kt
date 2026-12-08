package com.maksimowiczm.findmyip.features.monitoring.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maksimowiczm.core.compose.extensions.add
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.ArrowBack
import com.maksimowiczm.core.compose.icons.outlined.Check
import com.maksimowiczm.core.compose.icons.outlined.Close
import com.maksimowiczm.core.compose.icons.outlined.MoreVert
import com.maksimowiczm.findmyip.capabilities.resources.stringResource
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.resources.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun MonitoringScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: MonitoringViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MonitoringScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleBackgroundService = viewModel::toggleBackgroundService,
        onTogglePeriodicChecks = viewModel::togglePeriodicChecks,
        onSetPeriodicCheckInterval = viewModel::setPeriodicCheckInterval,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MonitoringScreen(
    uiState: MonitoringUiState,
    onBack: () -> Unit,
    onToggleBackgroundService: (Boolean) -> Unit,
    onTogglePeriodicChecks: (Boolean) -> Unit,
    onSetPeriodicCheckInterval: (Duration) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.headline_background_monitoring)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            Icons.Outlined.ArrowBack,
                            contentDescription = stringResource(Res.string.action_go_back),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection).fillMaxWidth(),
            contentPadding = contentPadding.add(vertical = 8.dp, horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            item {
                SegmentedListItem(
                    selected = uiState.isBackgroundServiceEnabled,
                    onClick = { onToggleBackgroundService(!uiState.isBackgroundServiceEnabled) },
                    shapes =
                        ListItemDefaults.segmentedShapes(
                            index = 0,
                            count = 2,
                        ),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    content = {
                        Text(stringResource(Res.string.headline_always_on))
                    },
                    supportingContent = {
                        Text(stringResource(Res.string.description_always_on))
                    },
                    trailingContent = {
                        Switch(
                            checked = uiState.isBackgroundServiceEnabled,
                            onCheckedChange = null,
                            thumbContent = {
                                Icon(
                                    if (uiState.isBackgroundServiceEnabled) Icons.Outlined.Check
                                    else Icons.Outlined.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(SwitchDefaults.IconSize),
                                )
                            },
                        )
                    },
                )
            }
            item {
                SegmentedListItem(
                    selected = uiState.isPeriodicChecksEnabled,
                    onClick = { onTogglePeriodicChecks(!uiState.isPeriodicChecksEnabled) },
                    shapes =
                        ListItemDefaults.segmentedShapes(
                            index = 1,
                            count = 2,
                        ),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    content = {
                        Text(stringResource(Res.string.headline_periodic_checks))
                    },
                    supportingContent = {
                        Text(uiState.periodicCheckInterval.stringResource())
                    },
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            var showMenu by remember { mutableStateOf(false) }

                            Box {
                                IconButton(
                                    onClick = { showMenu = true },
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(
                                        Icons.Outlined.MoreVert,
                                        contentDescription =
                                            stringResource(Res.string.action_open_menu),
                                    )
                                }
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                ) {
                                    MonitoringUiState.predefinedIntervals.forEach { interval ->
                                        DropdownMenuItem(
                                            text = { Text(interval.stringResource()) },
                                            onClick = {
                                                onSetPeriodicCheckInterval(interval)
                                                showMenu = false
                                            },
                                            leadingIcon =
                                                if (interval == uiState.periodicCheckInterval) {
                                                    {
                                                        Icon(
                                                            Icons.Outlined.Check,
                                                            contentDescription = null,
                                                        )
                                                    }
                                                } else null,
                                        )
                                    }
                                }
                            }
                            Switch(
                                checked = uiState.isPeriodicChecksEnabled,
                                onCheckedChange = null,
                                thumbContent = {
                                    Icon(
                                        if (uiState.isPeriodicChecksEnabled) Icons.Outlined.Check
                                        else Icons.Outlined.Close,
                                        contentDescription = null,
                                        modifier = Modifier.size(SwitchDefaults.IconSize),
                                    )
                                },
                            )
                        }
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun MonitoringScreenDisabledPreview() {
    FindMyIpTheme {
        MonitoringScreen(
            uiState =
                MonitoringUiState(
                    isBackgroundServiceEnabled = false,
                    isPeriodicChecksEnabled = false,
                ),
            onBack = {},
            onToggleBackgroundService = {},
            onTogglePeriodicChecks = {},
            onSetPeriodicCheckInterval = {},
        )
    }
}

@Preview
@Composable
private fun MonitoringScreenEnabledPreview() {
    FindMyIpTheme {
        MonitoringScreen(
            uiState =
                MonitoringUiState(
                    isBackgroundServiceEnabled = true,
                    isPeriodicChecksEnabled = true,
                    periodicCheckInterval = 15.minutes,
                ),
            onBack = {},
            onToggleBackgroundService = {},
            onTogglePeriodicChecks = {},
            onSetPeriodicCheckInterval = {},
        )
    }
}
