package com.maksimowiczm.findmyip.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.ArrowBack
import com.maksimowiczm.core.compose.icons.outlined.Cloud
import com.maksimowiczm.core.compose.icons.outlined.Code
import com.maksimowiczm.core.compose.icons.outlined.Engineering
import com.maksimowiczm.core.compose.icons.outlined.Language
import com.maksimowiczm.core.compose.icons.outlined.Notifications
import com.maksimowiczm.core.compose.icons.outlined.PrivacyTip
import com.maksimowiczm.core.compose.icons.outlined.VolunteerActivism
import com.maksimowiczm.findmyip.capabilities.config.LocalFindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private data class SettingItem(
    val icon: ImageVector,
    val title: StringResource,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onProvider: () -> Unit,
    onNotifications: (() -> Unit)?,
    onMonitoring: (() -> Unit)?,
    onLanguage: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val config = LocalFindMyIpConfig.current
    val uriHandler = LocalUriHandler.current

    val settingItems =
        remember(onNotifications, onMonitoring, onLanguage, config, uriHandler) {
            listOfNotNull(
                SettingItem(
                    icon = Icons.Outlined.Cloud,
                    title = Res.string.headline_provider,
                    onClick = onProvider,
                ),
                onMonitoring?.let {
                    SettingItem(
                        icon = Icons.Outlined.Engineering,
                        title = Res.string.headline_background_monitoring,
                        onClick = it,
                    )
                },
                onNotifications?.let {
                    SettingItem(
                        icon = Icons.Outlined.Notifications,
                        title = Res.string.headline_notifications,
                        onClick = it,
                    )
                },
                onLanguage?.let {
                    SettingItem(
                        icon = Icons.Outlined.Language,
                        title = Res.string.headline_language,
                        onClick = it,
                    )
                },
                SettingItem(
                    icon = Icons.Outlined.PrivacyTip,
                    title = Res.string.headline_privacy_policy,
                    onClick = { uriHandler.openUri(config.privacyPolicyUri) },
                ),
                SettingItem(
                    icon = Icons.Outlined.Code,
                    title = Res.string.headline_source_code,
                    onClick = { uriHandler.openUri(config.sourceCodeUri) },
                ),
            )
        }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text(stringResource(Res.string.headline_settings)) },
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
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = contentPadding,
        ) {
            item {
                Button(
                    onClick = { uriHandler.openUri(config.sponsorUri) },
                    modifier = modifier.height(96.dp).padding(horizontal = 16.dp),
                    shapes = ButtonDefaults.shapes(),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    contentPadding = PaddingValues(horizontal = 48.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Outlined.VolunteerActivism,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                        )
                        Column {
                            Text(
                                text = stringResource(Res.string.headline_sponsor),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                text = stringResource(Res.string.description_support_growth),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
            item {
                AnimatedWavyLine(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 4.dp,
                    modifier = Modifier.fillMaxWidth().height(16.dp),
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
            itemsIndexed(settingItems) { index, item ->
                SegmentedListItem(
                    onClick = item.onClick,
                    shapes =
                        ListItemDefaults.segmentedShapes(
                            index = index,
                            count = settingItems.size,
                        ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                    leadingContent = {
                        Icon(
                            item.icon,
                            contentDescription = null,
                        )
                    },
                ) {
                    Text(stringResource(item.title))
                }
                if (index != settingItems.lastIndex) Spacer(Modifier.height(2.dp))
            }
        }
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    FindMyIpTheme {
        SettingsScreen(
            onBack = {},
            onProvider = {},
            onNotifications = {},
            onMonitoring = {},
            onLanguage = {},
        )
    }
}
