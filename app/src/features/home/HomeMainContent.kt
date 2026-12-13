package com.maksimowiczm.findmyip.features.home

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.Search
import com.maksimowiczm.core.compose.utility.rememberInteractionAnimatedShape
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.resources.*
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeMainContent(
    uiState: HomeUiState,
    history: Flow<PagingData<IpAddressEntry>>,
    onRefresh: () -> Unit,
    onCopyAddress: (IpAddress) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val historyItems = history.collectAsLazyPagingItems()
    val hasCurrent = uiState.current.isNotEmpty()
    val hasHistory = historyItems.itemCount > 0
    val isHistoryEmpty = !hasHistory && (historyItems.loadState.refresh is LoadState.NotLoading)
    val pullState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = pullState,
        enabled = uiState.providers.isNotEmpty(),
        indicator = {
            HomeLoadingIndicator(
                state = pullState,
                isRefreshing = uiState.isRefreshing,
                contentPadding = PaddingValues(top = contentPadding.calculateTopPadding()),
                modifier = Modifier.align(Alignment.TopCenter),
            )
        },
    ) {
        if (!hasCurrent && isHistoryEmpty)
            Column(
                modifier =
                    Modifier.matchParentSize()
                        .verticalScroll(rememberScrollState())
                        .padding(contentPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(Res.string.message_no_ip_addresses_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        else
            LazyColumn(
                modifier = Modifier.matchParentSize(),
                contentPadding = contentPadding,
            ) {
                if (hasCurrent) {
                    item {
                        Text(
                            text = stringResource(Res.string.headline_current),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    itemsIndexed(
                        items = uiState.current,
                        key = { _, entry -> entry.uniqueId },
                    ) { index, entry ->
                        val interactionSource = remember { MutableInteractionSource() }
                        val shape =
                            rememberInteractionAnimatedShape(
                                shapes =
                                    IpAddressCardDefaults.interactionShapes(
                                        index,
                                        uiState.current.size,
                                    ),
                                interactionSource = interactionSource,
                            )

                        when (entry) {
                            is CurrentIpAddressEntry.Error ->
                                CurrentIpAddressErrorCard(
                                    entry = entry,
                                    interactionSource = interactionSource,
                                    modifier = Modifier.animateItem(),
                                    shape = shape,
                                )

                            is CurrentIpAddressEntry.Success ->
                                CurrentIpAddressCard(
                                    entry = entry,
                                    onClick = { onCopyAddress(entry.address) },
                                    interactionSource = interactionSource,
                                    modifier = Modifier.animateItem(),
                                    shape = shape,
                                )
                        }

                        if (index != uiState.current.lastIndex) Spacer(Modifier.height(2.dp))
                    }
                }
                if (hasCurrent && hasHistory) {
                    item {
                        Spacer(Modifier.height(16.dp))
                    }
                }
                if (hasHistory) {
                    item {
                        Text(
                            text = stringResource(Res.string.headline_history),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    items(
                        count = historyItems.itemCount,
                        key = historyItems.itemKey { it.uniqueId },
                    ) { index ->
                        val entry = historyItems[index]
                        if (entry != null) {
                            val interactionSource = remember { MutableInteractionSource() }
                            val shape =
                                rememberInteractionAnimatedShape(
                                    shapes =
                                        IpAddressCardDefaults.interactionShapes(
                                            index,
                                            historyItems.itemCount,
                                        ),
                                    interactionSource = interactionSource,
                                )

                            IpAddressCard(
                                entry = entry,
                                onClick = { onCopyAddress(entry.address) },
                                interactionSource = interactionSource,
                                modifier = Modifier.animateItem(),
                                colors = IpAddressCardDefaults.colors(),
                                shape = shape,
                            )

                            if (index != historyItems.itemCount - 1) Spacer(Modifier.height(2.dp))
                        }
                    }
                }
            }
    }
}

@Preview
@Composable
private fun HomeMainContentPreview() {
    FindMyIpTheme {
        HomeMainContent(
            uiState =
                HomeUiState(
                    current =
                        listOf(
                            CurrentIpAddressEntry.Success(
                                uniqueId = "1",
                                timestamp =
                                    Instant.fromEpochSeconds(1700000001)
                                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                                address =
                                    IpAddress.V4(
                                        0x7F000001u,
                                    ),
                                transports = listOf(Transport.Wifi),
                                provider = "ipify IPv4",
                            ),
                            CurrentIpAddressEntry.Success(
                                uniqueId = "2",
                                timestamp =
                                    Instant.fromEpochSeconds(1700000362)
                                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                                address =
                                    IpAddress.V4(
                                        0xC0A80164u,
                                    ),
                                transports = listOf(Transport.Ethernet),
                                provider = "ipify IPv4",
                            ),
                        ),
                    providers = emptyList(),
                    searchFilter = SearchFilter(),
                    isRefreshing = true,
                ),
            history =
                remember {
                    flowOf(
                        PagingData.from(
                            listOf(
                                IpAddressEntry(
                                    uniqueId = "3",
                                    timestamp =
                                        Instant.fromEpochSeconds(1700000723)
                                            .toLocalDateTime(TimeZone.currentSystemDefault()),
                                    address =
                                        IpAddress.V6(
                                            0x20010db800000000uL,
                                            0x0000000000000001uL,
                                        ),
                                    transports = listOf(Transport.Cellular),
                                    provider = "ipify IPv6",
                                ),
                            ),
                        ),
                    )
                },
            onRefresh = {},
            onCopyAddress = {},
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview
@Composable
private fun HomeMainContentErrorPreview() {
    FindMyIpTheme {
        HomeMainContent(
            uiState =
                HomeUiState(
                    current =
                        listOf(
                            CurrentIpAddressEntry.Error(
                                uniqueId = "1",
                                provider = "ipify IPv4",
                                stackTrace = "java.net.UnknownHostException: api.ipify.org",
                            ),
                            CurrentIpAddressEntry.Error(
                                uniqueId = "2",
                                provider = "ipify IPv4",
                                stackTrace =
                                    "java.net.UnknownHostException: api.ipify.org\n\tat java.net.InetAddress.getAllByName(InetAddress.java:123)",
                            ),
                        ),
                    providers = emptyList(),
                    searchFilter = SearchFilter(),
                    isRefreshing = false,
                ),
            history = remember { flowOf(PagingData.empty()) },
            onRefresh = {},
            onCopyAddress = {},
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Preview
@Composable
private fun HomeMainContentEmptyPreview() {
    FindMyIpTheme {
        HomeMainContent(
            uiState =
                HomeUiState(
                    current = emptyList(),
                    providers = emptyList(),
                    searchFilter = SearchFilter(),
                    isRefreshing = false,
                ),
            history = remember { flowOf(PagingData.empty()) },
            onRefresh = {},
            onCopyAddress = {},
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize(),
        )
    }
}
