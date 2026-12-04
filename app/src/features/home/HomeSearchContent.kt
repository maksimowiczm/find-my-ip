package com.maksimowiczm.findmyip.features.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.maksimowiczm.core.compose.extensions.bottom
import com.maksimowiczm.core.compose.extensions.horizontal
import com.maksimowiczm.core.compose.extensions.plus
import com.maksimowiczm.core.compose.extensions.top
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.ArrowDropDown
import com.maksimowiczm.core.compose.icons.outlined.Check
import com.maksimowiczm.core.compose.icons.outlined.History
import com.maksimowiczm.core.compose.icons.outlined.NorthWest
import com.maksimowiczm.core.compose.icons.outlined.Search
import com.maksimowiczm.core.compose.icons.outlined.WavingHand
import com.maksimowiczm.core.compose.utility.LocalDateFormatter
import com.maksimowiczm.core.compose.utility.rememberInteractionAnimatedShape
import com.maksimowiczm.findmyip.capabilities.resources.Icon
import com.maksimowiczm.findmyip.capabilities.resources.stringResource
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.core.common.domain.IpAddress
import com.maksimowiczm.findmyip.core.common.domain.Transport
import com.maksimowiczm.findmyip.resources.*
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun HomeSearchContent(
    uiState: HomeUiState,
    searchResults: Flow<PagingData<IpAddressEntry>>,
    contentPadding: PaddingValues,
    onSearchFilter: (SearchFilter) -> Unit,
    onFill: (String) -> Unit,
    onSearch: (String) -> Unit,
    onCopyAddress: (IpAddress) -> Unit,
    modifier: Modifier = Modifier,
) {
    val results = searchResults.collectAsLazyPagingItems()
    val filterHeight = remember { mutableIntStateOf(0) }
    var showDateRangePicker by rememberSaveable { mutableStateOf(false) }

    if (showDateRangePicker) {
        val pickerState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start =
                            pickerState.selectedStartDateMillis?.let {
                                Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).date
                            }
                        val end =
                            pickerState.selectedEndDateMillis?.let {
                                Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC).date
                            }

                        if (start == null || end == null) return@TextButton

                        onSearchFilter(
                            uiState.searchFilter.copy(
                                dateRange = DateRange(start, end),
                            ),
                        )
                        showDateRangePicker = false
                    },
                    shapes = ButtonDefaults.shapes(),
                    enabled =
                        pickerState.selectedStartDateMillis != null &&
                            pickerState.selectedEndDateMillis != null,
                ) {
                    Text(stringResource(Res.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDateRangePicker = false },
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(Res.string.action_cancel))
                }
            },
        ) {
            Box(Modifier.padding(top = 16.dp)) {
                DateRangePicker(
                    state = pickerState,
                    modifier = Modifier,
                )
            }
        }
    }

    Box(modifier) {
        LazyRow(
            modifier = Modifier.zIndex(1000f).onSizeChanged { filterHeight.value = it.height },
            contentPadding =
                contentPadding.horizontal() +
                    contentPadding.top() +
                    PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                var expanded by rememberSaveable { mutableStateOf(false) }
                val dateFormatter = LocalDateFormatter.current
                val dateRange = uiState.searchFilter.dateRange
                val now = remember {
                    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                }

                FilterChip(
                    selected = dateRange != null,
                    onClick = { expanded = !expanded },
                    label = {
                        if (dateRange == null) {
                            Text(stringResource(Res.string.headline_date))
                        } else {
                            Text(
                                dateFormatter.formatDateRange(
                                    start = dateRange.start,
                                    end = dateRange.end,
                                    includeYear =
                                        dateRange.start.year != dateRange.end.year ||
                                            dateRange.start.year != now.year,
                                ),
                            )
                        }
                        DropdownMenuPopup(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                        ) {
                            val today =
                                Clock.System.now()
                                    .toLocalDateTime(TimeZone.currentSystemDefault())
                                    .date
                            val presets =
                                listOf(
                                    stringResource(Res.string.option_all_time) to null,
                                    stringResource(Res.string.option_today) to
                                        DateRange(today, today),
                                    stringResource(Res.string.option_yesterday) to
                                        DateRange(
                                            today - DatePeriod(days = 1),
                                            today - DatePeriod(days = 1),
                                        ),
                                )
                            val count = presets.size + 1
                            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, count)) {
                                presets.forEachIndexed { index, [label, range] ->
                                    DropdownMenuItem(
                                        checked = dateRange == range,
                                        onCheckedChange = {
                                            onSearchFilter(
                                                uiState.searchFilter.copy(dateRange = range),
                                            )
                                            expanded = false
                                        },
                                        text = { Text(label) },
                                        shapes = MenuDefaults.itemShape(index, count),
                                        checkedLeadingIcon = {
                                            Icon(Icons.Outlined.Check, contentDescription = null)
                                        },
                                    )
                                    Spacer(Modifier.height(2.dp))
                                }
                                DropdownMenuItem(
                                    checked = presets.none { it.second == dateRange },
                                    onCheckedChange = {
                                        expanded = false
                                        showDateRangePicker = true
                                    },
                                    text = { Text(stringResource(Res.string.option_custom_range)) },
                                    shapes = MenuDefaults.itemShape(presets.size, count),
                                    checkedLeadingIcon = {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                                        )
                                    },
                                )
                            }
                        }
                    },
                    trailingIcon = {
                        Icon(
                            Icons.Outlined.ArrowDropDown,
                            contentDescription =
                                stringResource(Res.string.action_choose_date_range),
                        )
                    },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                )
            }
            item {
                var expanded by rememberSaveable { mutableStateOf(false) }
                val selectedIds =
                    remember(uiState.searchFilter.providerIds) { uiState.searchFilter.providerIds }
                val providers =
                    remember(uiState.providers, selectedIds) {
                        uiState.providers +
                            (selectedIds - uiState.providers.map { it.id }.toSet()).map {
                                ProviderOption(it, it.value.toString())
                            }
                    }

                FilterChip(
                    selected = selectedIds.isNotEmpty(),
                    onClick = { expanded = !expanded },
                    label = {
                        val firstSelectedId = selectedIds.firstOrNull()
                        val selectedProvider = providers.firstOrNull { it.id == firstSelectedId }
                        Text(
                            if (selectedProvider == null)
                                stringResource(Res.string.headline_provider)
                            else
                                buildString {
                                    append(selectedProvider.name)
                                    if (selectedIds.size > 1) append("+${selectedIds.size - 1}")
                                },
                        )
                        DropdownMenuPopup(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                        ) {
                            if (providers.isNotEmpty()) {
                                DropdownMenuGroup(
                                    shapes = MenuDefaults.groupShape(0, providers.size),
                                ) {
                                    providers.forEachIndexed { index, provider ->
                                        val checked = provider.id in selectedIds
                                        DropdownMenuItem(
                                            checked = checked,
                                            onCheckedChange = {
                                                onSearchFilter(
                                                    uiState.searchFilter.copy(
                                                        providerIds =
                                                            if (checked) selectedIds - provider.id
                                                            else selectedIds + provider.id,
                                                    ),
                                                )
                                            },
                                            text = { Text(provider.name) },
                                            shapes = MenuDefaults.itemShape(index, providers.size),
                                            checkedLeadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = null,
                                                    modifier =
                                                        Modifier.size(MenuDefaults.LeadingIconSize),
                                                )
                                            },
                                        )
                                        if (index != providers.lastIndex)
                                            Spacer(Modifier.height(2.dp))
                                    }
                                }
                            }
                        }
                    },
                    trailingIcon = {
                        Icon(
                            Icons.Outlined.ArrowDropDown,
                            contentDescription = stringResource(Res.string.action_choose_provider),
                        )
                    },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                )
            }
            item {
                var expanded by rememberSaveable { mutableStateOf(false) }

                FilterChip(
                    selected = uiState.searchFilter.transportsAny.isNotEmpty(),
                    onClick = { expanded = !expanded },
                    label = {
                        val text =
                            if (uiState.searchFilter.transportsAny.isEmpty())
                                stringResource(Res.string.headline_transport)
                            else
                                buildString {
                                    append(
                                        uiState.searchFilter.transportsAny.first().stringResource(),
                                    )
                                    if (uiState.searchFilter.transportsAny.size > 1)
                                        append("+${uiState.searchFilter.transportsAny.size - 1}")
                                }
                        Text(text)
                        DropdownMenuPopup(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                        ) {
                            DropdownMenuGroup(
                                shapes = MenuDefaults.groupShape(0, Transport.Physical.all.size),
                            ) {
                                Transport.Physical.all.forEachIndexed { i, entry ->
                                    val checked = uiState.searchFilter.transportsAny.contains(entry)

                                    DropdownMenuItem(
                                        checked = checked,
                                        onCheckedChange = {
                                            onSearchFilter(
                                                uiState.searchFilter.copy(
                                                    transportsAny =
                                                        if (checked)
                                                            uiState.searchFilter.transportsAny -
                                                                entry
                                                        else
                                                            uiState.searchFilter.transportsAny +
                                                                entry,
                                                ),
                                            )
                                        },
                                        text = { Text(entry.stringResource()) },
                                        shapes =
                                            MenuDefaults.itemShape(i, Transport.Physical.all.size),
                                        leadingIcon = {
                                            entry.Icon(
                                                contentDescription = null,
                                                modifier =
                                                    Modifier.size(MenuDefaults.LeadingIconSize),
                                            )
                                        },
                                        checkedLeadingIcon = {
                                            entry.Icon(
                                                contentDescription = null,
                                                modifier =
                                                    Modifier.size(MenuDefaults.LeadingIconSize),
                                            )
                                        },
                                    )
                                    if (i != Transport.Physical.all.lastIndex)
                                        Spacer(Modifier.height(2.dp))
                                }
                            }
                        }
                    },
                    trailingIcon = {
                        Icon(
                            Icons.Outlined.ArrowDropDown,
                            contentDescription = stringResource(Res.string.action_choose_transport),
                        )
                    },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                )
            }
            item {
                val selected = Transport.Vpn in uiState.searchFilter.transportsAll
                FilterChip(
                    selected = selected,
                    onClick = {
                        onSearchFilter(
                            uiState.searchFilter.copy(
                                transportsAll =
                                    if (selected) uiState.searchFilter.transportsAll - Transport.Vpn
                                    else uiState.searchFilter.transportsAll + Transport.Vpn,
                            ),
                        )
                    },
                    label = { Text(Transport.Vpn.stringResource()) },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                )
            }
        }
        if (uiState.isSearchActive && results.itemCount == 0) {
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
        } else {
            LazyColumn(
                contentPadding =
                    contentPadding.horizontal() +
                        contentPadding.bottom() +
                        PaddingValues(
                            top = LocalDensity.current.run { filterHeight.value.toDp() },
                        ),
            ) {
                if (uiState.isSearchActive) {
                    items(
                        count = results.itemCount,
                        key = results.itemKey { it.uniqueId },
                    ) { index ->
                        val entry = results[index]
                        if (entry != null) {
                            val interactionSource = remember { MutableInteractionSource() }
                            val shape =
                                rememberInteractionAnimatedShape(
                                    shapes =
                                        IpAddressCardDefaults.interactionShapes(
                                            index,
                                            results.itemCount,
                                        ),
                                    interactionSource = interactionSource,
                                )

                            IpAddressCard(
                                entry = entry,
                                onClick = { onCopyAddress(entry.address) },
                                interactionSource = interactionSource,
                                shape = shape,
                                modifier = Modifier.padding(horizontal = 16.dp).animateItem(),
                            )
                            if (index != results.itemCount - 1) Spacer(Modifier.height(2.dp))
                        }
                    }
                } else {
                    item {
                        SupportedQueriesCard(
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                    items(uiState.searchHistory) { item ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = item,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Outlined.History,
                                    contentDescription = null,
                                )
                            },
                            trailingContent = {
                                IconButton(onClick = { onFill(item) }) {
                                    Icon(
                                        Icons.Outlined.NorthWest,
                                        contentDescription =
                                            stringResource(Res.string.action_fill_search_query),
                                    )
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable { onSearch(item) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportedQueriesCard(
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.WavingHand,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    text = stringResource(Res.string.headline_supported_queries),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                text = stringResource(Res.string.description_supported_queries_help),
                style = MaterialTheme.typography.bodyMedium,
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                val examples =
                    listOf(
                        "192.168.1.1",
                        "192.168.1",
                        "192.168.*.*",
                        "10.0.0.0/8",
                        "192.168.1.10-192.168.1.50",
                    )
                examples.forEach { example ->
                    Text(
                        text = example,
                        style =
                            MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeSearchContentPreview() {
    var searchFilter by remember { mutableStateOf(SearchFilter()) }

    FindMyIpTheme {
        HomeSearchContent(
            uiState =
                HomeUiState(
                    current = emptyList(),
                    recent = emptyList(),
                    searchHistory = listOf("192.168.1.*", "192.168.1.0/24"),
                    providers = emptyList(),
                    searchFilter = searchFilter,
                    isRefreshing = false,
                    isSearchActive = false,
                ),
            searchResults = remember { flowOf(PagingData.empty()) },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            onSearchFilter = { searchFilter = it },
            onFill = {},
            onSearch = {},
            onCopyAddress = {},
        )
    }
}
