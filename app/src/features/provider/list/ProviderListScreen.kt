package com.maksimowiczm.findmyip.features.provider.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.Add
import com.maksimowiczm.core.compose.icons.outlined.ArrowBack
import com.maksimowiczm.core.compose.icons.outlined.Delete
import com.maksimowiczm.core.compose.saveable.jsonSaver
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProviderListScreen(
    onBack: () -> Unit,
    onAddProvider: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: ProviderListViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProviderListScreen(
        uiState = uiState,
        onBack = onBack,
        onAddProvider = onAddProvider,
        onToggleProvider = viewModel::toggleProvider,
        onDelete = viewModel::deleteProvider,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ProviderListScreen(
    uiState: List<ProviderItemUiState>,
    onBack: () -> Unit,
    onAddProvider: () -> Unit,
    onToggleProvider: (ProviderId, Boolean) -> Unit,
    onDelete: (ProviderId) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by
        rememberSaveable(stateSaver = jsonSaver()) { mutableStateOf<ProviderId?>(null) }
    when (val id = showDeleteDialog) {
        is ProviderId -> {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                title = { Text(stringResource(Res.string.question_delete_provider)) },
                text = { Text(stringResource(Res.string.message_delete_provider_description)) },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = null
                            onDelete(id)
                        },
                        shapes = ButtonDefaults.shapes(),
                        colors =
                            ButtonDefaults.buttonColors(
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                            ),
                    ) {
                        Text(stringResource(Res.string.action_delete))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = null },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(stringResource(Res.string.action_cancel))
                    }
                },
            )
        }
        else -> Unit
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.headline_provider)) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            Icons.Outlined.ArrowBack,
                            stringResource(Res.string.action_go_back),
                        )
                    }
                },
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            contentPadding = contentPadding,
        ) {
            itemsIndexed(uiState) { index, provider ->
                SegmentedListItem(
                    selected = provider.isActive,
                    onClick = { onToggleProvider(provider.id, !provider.isActive) },
                    shapes =
                        ListItemDefaults.segmentedShapes(
                            index = index,
                            count = uiState.size + 1,
                        ),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    leadingContent = {
                        Checkbox(
                            checked = provider.isActive,
                            onCheckedChange = null,
                        )
                    },
                    supportingContent = {
                        Text(provider.url)
                    },
                    trailingContent = {
                        IconButton(
                            onClick = { showDeleteDialog = provider.id },
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = stringResource(Res.string.action_delete),
                            )
                        }
                    },
                    content = {
                        Text(provider.title)
                    },
                )
            }
            item {
                SegmentedListItem(
                    selected = false,
                    onClick = onAddProvider,
                    shapes =
                        ListItemDefaults.segmentedShapes(
                            index = uiState.size,
                            count = uiState.size + 1,
                        ),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    leadingContent = {
                        IconButton(
                            onClick = onAddProvider,
                            shapes = IconButtonDefaults.shapes(),
                        ) {
                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = null,
                            )
                        }
                    },
                    content = {
                        Text(stringResource(Res.string.action_add_custom_provider))
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun ProviderListScreenPreview() {
    FindMyIpTheme {
        ProviderListScreen(
            uiState =
                listOf(
                    ProviderItemUiState(
                        id = ProviderId(),
                        title = "ipify IPv4",
                        url = "api.ipify.org",
                        isActive = true,
                    ),
                    ProviderItemUiState(
                        id = ProviderId(),
                        title = "ipify IPv6",
                        url = "api64.ipify.org",
                        isActive = true,
                    ),
                ),
            onBack = {},
            onAddProvider = {},
            onToggleProvider = { _, _ -> },
            onDelete = {},
        )
    }
}
