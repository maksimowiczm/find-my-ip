package com.maksimowiczm.findmyip.features.notifications

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.maksimowiczm.core.compose.extensions.add
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.ArrowBack
import com.maksimowiczm.core.compose.icons.outlined.Check
import com.maksimowiczm.core.compose.icons.outlined.Close
import com.maksimowiczm.findmyip.capabilities.components.LoadingScreen
import com.maksimowiczm.findmyip.capabilities.resources.Icon
import com.maksimowiczm.findmyip.capabilities.resources.stringResource
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
internal fun NotificationScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: NotificationsViewModel = koinViewModel()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    var showPermissionDeniedDialog by rememberSaveable { mutableStateOf(false) }

    val activity = LocalActivity.current
    if (activity == null || uiState == null) {
        return LoadingScreen(onBack)
    }

    val permissionState =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS) {
                if (it) viewModel.toggleNotifyOnIpChange(true)
                else if (
                    !ActivityCompat.shouldShowRequestPermissionRationale(
                        activity,
                        Manifest.permission.POST_NOTIFICATIONS,
                    )
                ) {
                    showPermissionDeniedDialog = true
                }
            }
        else
            remember {
                object : PermissionState {
                    override val permission = ""
                    override val status = PermissionStatus.Granted

                    override fun launchPermissionRequest() = Unit
                }
            }

    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDeniedDialog = false },
            title = { Text(stringResource(Res.string.headline_permission_required)) },
            text = { Text(stringResource(Res.string.message_notification_permission_required)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDeniedDialog = false
                        val intent =
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName)
                            }
                        if (intent.resolveActivity(activity.packageManager) == null) {
                            intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                            intent.data = Uri.fromParts("package", activity.packageName, null)
                        }
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        activity.startActivity(intent)
                    },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.action_open_settings))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPermissionDeniedDialog = false },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.action_cancel))
                }
            },
        )
    }

    NotificationScreen(
        uiState =
            remember(permissionState.status, uiState) {
                if (permissionState.status.isGranted) uiState
                else uiState.copy(isNotifyOnIpChangeEnabled = false)
            },
        onBack = onBack,
        onToggleNotifyOnIpChange = { enabled ->
            if (enabled) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    permissionState.launchPermissionRequest()
                else viewModel.toggleNotifyOnIpChange(true)
            } else {
                viewModel.toggleNotifyOnIpChange(false)
            }
        },
        onToggleTransport = { transport, isEnabled ->
            viewModel.toggleTransport(transport, isEnabled)
        },
        onToggleProvider = { id, isEnabled ->
            viewModel.toggleProvider(id, isEnabled)
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NotificationScreen(
    uiState: NotificationUiState,
    onBack: () -> Unit,
    onToggleNotifyOnIpChange: (Boolean) -> Unit,
    onToggleTransport: (Transport, Boolean) -> Unit,
    onToggleProvider: (ProviderId, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.headline_notifications)) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                ToggleButton(
                    checked = uiState.isNotifyOnIpChangeEnabled,
                    onCheckedChange = { onToggleNotifyOnIpChange(it) },
                    shapes =
                        ToggleButtonDefaults.shapes(
                            checkedShape = ToggleButtonDefaults.shapes().shape,
                        ),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    colors =
                        ToggleButtonDefaults.toggleButtonColors(
                            checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(Res.string.action_notify_on_ip_change),
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = uiState.isNotifyOnIpChangeEnabled,
                            onCheckedChange = null,
                            thumbContent = {
                                Icon(
                                    if (uiState.isNotifyOnIpChangeEnabled) Icons.Outlined.Check
                                    else Icons.Outlined.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(SwitchDefaults.IconSize),
                                )
                            },
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text =
                            if (uiState.isNotifyOnIpChangeEnabled) {
                                stringResource(Res.string.message_notifications_description)
                            } else {
                                stringResource(Res.string.message_notifications_not_allowed)
                            },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }

            if (uiState.isNotifyOnIpChangeEnabled) {
                if (uiState.transportStates.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.headline_transport),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                uiState.transportStates.forEachIndexed { index, transportState ->
                                    SegmentedListItem(
                                        selected = transportState.isEnabled,
                                        onClick = {
                                            onToggleTransport(
                                                transportState.transport,
                                                !transportState.isEnabled,
                                            )
                                        },
                                        shapes =
                                            ListItemDefaults.segmentedShapes(
                                                index = index,
                                                count = uiState.transportStates.size,
                                            ),
                                        colors =
                                            ListItemDefaults.segmentedColors(
                                                containerColor =
                                                    MaterialTheme.colorScheme.surfaceContainer,
                                            ),
                                        leadingContent = {
                                            transportState.transport.Icon()
                                        },
                                        content = {
                                            Text(transportState.transport.stringResource())
                                        },
                                        trailingContent = {
                                            Switch(
                                                checked = transportState.isEnabled,
                                                onCheckedChange = null,
                                                thumbContent = {
                                                    Icon(
                                                        if (transportState.isEnabled)
                                                            Icons.Outlined.Check
                                                        else Icons.Outlined.Close,
                                                        contentDescription = null,
                                                        modifier =
                                                            Modifier.size(SwitchDefaults.IconSize),
                                                    )
                                                },
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.providerStates.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.headline_provider),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                uiState.providerStates.forEachIndexed { index, providerState ->
                                    SegmentedListItem(
                                        selected = providerState.isEnabled,
                                        onClick = {
                                            onToggleProvider(
                                                providerState.id,
                                                !providerState.isEnabled,
                                            )
                                        },
                                        shapes =
                                            ListItemDefaults.segmentedShapes(
                                                index = index,
                                                count = uiState.providerStates.size,
                                            ),
                                        colors =
                                            ListItemDefaults.segmentedColors(
                                                containerColor =
                                                    MaterialTheme.colorScheme.surfaceContainer,
                                            ),
                                        content = {
                                            Text(providerState.name)
                                        },
                                        trailingContent = {
                                            Switch(
                                                checked = providerState.isEnabled,
                                                onCheckedChange = null,
                                                thumbContent = {
                                                    Icon(
                                                        if (providerState.isEnabled)
                                                            Icons.Outlined.Check
                                                        else Icons.Outlined.Close,
                                                        contentDescription = null,
                                                        modifier =
                                                            Modifier.size(SwitchDefaults.IconSize),
                                                    )
                                                },
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun NotificationScreenOnPreview() {
    FindMyIpTheme {
        NotificationScreen(
            uiState =
                NotificationUiState(
                    isNotifyOnIpChangeEnabled = true,
                    transportStates =
                        listOf(
                            TransportNotificationUiState(Transport.Wifi, isEnabled = true),
                            TransportNotificationUiState(Transport.Cellular, isEnabled = false),
                            TransportNotificationUiState(Transport.Ethernet, isEnabled = false),
                            TransportNotificationUiState(Transport.Bluetooth, isEnabled = false),
                            TransportNotificationUiState(Transport.Vpn, isEnabled = true),
                            TransportNotificationUiState(Transport.Other, isEnabled = false),
                        ),
                    providerStates =
                        listOf(
                            ProviderNotificationUiState(
                                ProviderId(),
                                "ipify IPv4",
                                isEnabled = true,
                            ),
                            ProviderNotificationUiState(
                                ProviderId(),
                                "ipify IPv6",
                                isEnabled = true,
                            ),
                            ProviderNotificationUiState(
                                ProviderId(),
                                "User provided title",
                                isEnabled = true,
                            ),
                        ),
                ),
            onBack = {},
            onToggleNotifyOnIpChange = {},
            onToggleTransport = { _, _ -> },
            onToggleProvider = { _, _ -> },
        )
    }
}

@Preview
@Composable
private fun NotificationScreenOffPreview() {
    FindMyIpTheme {
        NotificationScreen(
            uiState =
                NotificationUiState(
                    isNotifyOnIpChangeEnabled = false,
                    transportStates = emptyList(),
                    providerStates = emptyList(),
                ),
            onBack = {},
            onToggleNotifyOnIpChange = {},
            onToggleTransport = { _, _ -> },
            onToggleProvider = { _, _ -> },
        )
    }
}
