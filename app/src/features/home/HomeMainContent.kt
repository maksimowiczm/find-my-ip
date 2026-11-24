package com.maksimowiczm.findmyip.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.Search
import com.maksimowiczm.core.compose.utility.LocalDateFormatter
import com.maksimowiczm.findmyip.capabilities.resources.Icon
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.connection.domain.ConnectionType
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
internal fun HomeMainContent(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val hasCurrent = uiState.current.isNotEmpty()
    val hasRecent = uiState.recent.isNotEmpty()
    val pullState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = pullState,
        indicator = {
            HomeLoadingIndicator(
                state = pullState,
                isRefreshing = uiState.isRefreshing,
                contentPadding = PaddingValues(top = contentPadding.calculateTopPadding()),
                modifier = Modifier.align(Alignment.TopCenter),
            )
        },
    ) {
        if (!hasCurrent && !hasRecent)
            Column(
                modifier =
                    Modifier
                        .matchParentSize()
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
                    text = "No IP addresses found",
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
                            text = "Current",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    itemsIndexed(
                        items = uiState.current,
                    ) { index, entry ->
                        IpAddressCard(
                            entry = entry,
                            colors = IpAddressCardDefaults.currentCardColors(),
                            shape =
                                IpAddressCardDefaults.itemShape(
                                    index = index,
                                    total = uiState.current.size,
                                ),
                        )

                        if (index != uiState.current.lastIndex) Spacer(Modifier.height(2.dp))
                    }
                }
                if (hasCurrent && hasRecent) {
                    item {
                        Spacer(Modifier.height(16.dp))
                    }
                }
                if (hasRecent) {
                    item {
                        Text(
                            text = "Recent",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    itemsIndexed(
                        items = uiState.recent,
                    ) { index, entry ->
                        IpAddressCard(
                            entry = entry,
                            colors = IpAddressCardDefaults.colors(),
                            shape =
                                IpAddressCardDefaults.itemShape(
                                    index = index,
                                    total = uiState.recent.size,
                                ),
                        )

                        if (index != uiState.recent.lastIndex) Spacer(Modifier.height(2.dp))
                    }
                }
            }
    }
}

@Composable
private fun IpAddressCard(
    entry: IpAddressEntry,
    modifier: Modifier = Modifier,
    colors: IpAddressCardColors = IpAddressCardDefaults.colors(),
    shape: Shape = IpAddressCardDefaults.shape,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = colors.containerColor,
        contentColor = colors.contentColor,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = LocalDateFormatter.current.formatDateTime(entry.timestamp),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
                Spacer(
                    Modifier
                        .widthIn(min = 8.dp)
                        .weight(1f)
                )
                Text(
                    text = entry.provider,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                entry.connectionType.Icon(Modifier.size(24.dp))
                Text(
                    text = entry.address.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }
        }
    }
}

@Immutable
data class IpAddressCardColors(
    val containerColor: Color,
    val contentColor: Color,
)

object IpAddressCardDefaults {
    val shape: CornerBasedShape
        @Composable get() = MaterialTheme.shapes.large

    @Composable
    fun itemShape(index: Int, total: Int): Shape {
        return when {
            total <= 1 -> shape
            index == 0 ->
                shape.copy(
                    bottomStart = MaterialTheme.shapes.extraSmall.bottomStart,
                    bottomEnd = MaterialTheme.shapes.extraSmall.bottomEnd,
                )

            index == total - 1 ->
                shape.copy(
                    topStart = MaterialTheme.shapes.extraSmall.topStart,
                    topEnd = MaterialTheme.shapes.extraSmall.topEnd,
                )

            else -> MaterialTheme.shapes.extraSmall
        }
    }

    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor: Color = contentColorFor(containerColor),
    ): IpAddressCardColors =
        IpAddressCardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        )

    @Composable
    fun currentCardColors(
        containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
        contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    ): IpAddressCardColors =
        IpAddressCardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        )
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
                            IpAddressEntry(
                                timestamp =
                                    Instant.fromEpochSeconds(1700000001)
                                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                                address =
                                    IpAddress.V4(
                                        0x7F000001u,
                                    ),
                                connectionType = ConnectionType.Wifi,
                                provider = "ipify IPv4"
                            ),
                            IpAddressEntry(
                                timestamp =
                                    Instant.fromEpochSeconds(1700000362)
                                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                                address =
                                    IpAddress.V4(
                                        0xC0A80164u,
                                    ),
                                connectionType = ConnectionType.Ethernet,
                                provider = "ipify IPv4"
                            ),
                        ),
                    recent =
                        listOf(
                            IpAddressEntry(
                                timestamp =
                                    Instant.fromEpochSeconds(1700000723)
                                        .toLocalDateTime(TimeZone.currentSystemDefault()),
                                address =
                                    IpAddress.V6(
                                        0x20010db800000000uL,
                                        0x0000000000000001uL,
                                    ),
                                connectionType = ConnectionType.Cellular,
                                provider = "ipify IPv6"
                            ),
                        ),
                    searchHistory = listOf("192.168.1.1", "10.0.0.1", "localhost"),
                    searchFilter =
                        SearchFilter(
                            connectionTypes = emptySet(),
                            dateRange = null,
                        ),
                    isRefreshing = true,
                ),
            onRefresh = {},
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
                    recent = emptyList(),
                    searchHistory = emptyList(),
                    searchFilter =
                        SearchFilter(
                            connectionTypes = emptySet(),
                            dateRange = null,
                        ),
                    isRefreshing = false,
                ),
            onRefresh = {},
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize(),
        )
    }
}
