package com.maksimowiczm.findmyip.features.provider

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.ArrowBack
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.core.provider.domain.ProviderId
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProviderScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: ProviderViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProviderScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleProvider = viewModel::toggleProvider,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ProviderScreen(
    uiState: ProviderUiState,
    onBack: () -> Unit,
    onToggleProvider: (ProviderId, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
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
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    uiState.providers.forEachIndexed { index, provider ->
                        SegmentedListItem(
                            selected = provider.isSelected,
                            onClick = { onToggleProvider(provider.id, !provider.isSelected) },
                            shapes =
                                ListItemDefaults.segmentedShapes(
                                    index = index,
                                    count = uiState.providers.size,
                                ),
                            colors =
                                ListItemDefaults.segmentedColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                ),
                            leadingContent = {
                                Checkbox(
                                    checked = provider.isSelected,
                                    onCheckedChange = null,
                                )
                            },
                            supportingContent = {
                                Text(provider.url)
                            },
                        ) {
                            Text(provider.title)
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ProviderScreenPreview() {
    FindMyIpTheme {
        ProviderScreen(
            uiState =
                ProviderUiState(
                    providers =
                        listOf(
                            ProviderItemUiState(
                                id = ProviderId(),
                                title = "ipify IPv4",
                                url = "api.ipify.org",
                                isSelected = true,
                            ),
                            ProviderItemUiState(
                                id = ProviderId(),
                                title = "ipify IPv6",
                                url = "api64.ipify.org",
                                isSelected = true,
                            ),
                        ),
                ),
            onBack = {},
            onToggleProvider = { _, _ -> },
        )
    }
}
