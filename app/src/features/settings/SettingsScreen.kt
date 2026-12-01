package com.maksimowiczm.findmyip.features.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.ArrowBack
import com.maksimowiczm.core.compose.icons.outlined.Cloud
import com.maksimowiczm.core.compose.icons.outlined.Code
import com.maksimowiczm.core.compose.icons.outlined.Language
import com.maksimowiczm.core.compose.icons.outlined.PrivacyTip
import com.maksimowiczm.core.compose.icons.outlined.VolunteerActivism
import com.maksimowiczm.findmyip.capabilities.config.FindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.config.LocalFindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onProvider: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val config = LocalFindMyIpConfig.current
    val uriHandler = LocalUriHandler.current
    val openLanguageSettings = rememberOpenLanguageSettings()
    val itemCount = if (openLanguageSettings != null) 4 else 3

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
            verticalArrangement = Arrangement.spacedBy(16.dp),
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
            item {
                AnimatedWavyLine(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 4.dp,
                    modifier = Modifier.fillMaxWidth().height(16.dp),
                )
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    SegmentedListItem(
                        onClick = onProvider,
                        shapes = ListItemDefaults.segmentedShapes(index = 0, count = itemCount),
                        colors =
                            ListItemDefaults.segmentedColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        leadingContent = {
                            Icon(
                                Icons.Outlined.Cloud,
                                contentDescription = null,
                            )
                        },
                    ) {
                        Text(stringResource(Res.string.headline_provider))
                    }
                    if (openLanguageSettings != null) {
                        SegmentedListItem(
                            onClick = openLanguageSettings,
                            shapes = ListItemDefaults.segmentedShapes(index = 1, count = itemCount),
                            colors =
                                ListItemDefaults.segmentedColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                ),
                            leadingContent = {
                                Icon(
                                    Icons.Outlined.Language,
                                    contentDescription = null,
                                )
                            },
                        ) {
                            Text(stringResource(Res.string.headline_language))
                        }
                    }
                    SegmentedListItem(
                        onClick = { uriHandler.openUri(config.privacyPolicyUri) },
                        shapes =
                            ListItemDefaults.segmentedShapes(
                                index = itemCount - 2,
                                count = itemCount,
                            ),
                        colors =
                            ListItemDefaults.segmentedColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        leadingContent = {
                            Icon(
                                Icons.Outlined.PrivacyTip,
                                contentDescription = null,
                            )
                        },
                    ) {
                        Text(stringResource(Res.string.headline_privacy_policy))
                    }
                    SegmentedListItem(
                        onClick = { uriHandler.openUri(config.sourceCodeUri) },
                        shapes =
                            ListItemDefaults.segmentedShapes(
                                index = itemCount - 1,
                                count = itemCount,
                            ),
                        colors =
                            ListItemDefaults.segmentedColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        leadingContent = {
                            Icon(
                                Icons.Outlined.Code,
                                contentDescription = null,
                            )
                        },
                    ) {
                        Text(stringResource(Res.string.headline_source_code))
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    FindMyIpTheme {
        CompositionLocalProvider(LocalFindMyIpConfig provides FindMyIpConfig()) {
            SettingsScreen(onBack = {}, onProvider = {})
        }
    }
}
