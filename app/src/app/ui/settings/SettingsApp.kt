package com.maksimowiczm.findmyip.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.maksimowiczm.findmyip.app.FindMyIpConfig
import com.maksimowiczm.findmyip.app.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.app.ui.shared.icons.Icons
import com.maksimowiczm.findmyip.app.ui.shared.icons.outlined.ArrowBack
import com.maksimowiczm.findmyip.app.ui.shared.icons.outlined.Code
import com.maksimowiczm.findmyip.app.ui.shared.icons.outlined.PrivacyTip
import com.maksimowiczm.findmyip.app.ui.shared.icons.outlined.VolunteerActivism
import com.maksimowiczm.findmyip.app.ui.shared.utility.LocalFindMyIpConfig

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsApp(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val config = LocalFindMyIpConfig.current
    val uriHandler = LocalUriHandler.current

    Scaffold(
        modifier = modifier,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(
                            Icons.Outlined.ArrowBack,
                            "Go back",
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
                            imageVector = Icons.Outlined.VolunteerActivism,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                        )
                        Column {
                            Text(
                                text = "Sponsor",
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Text(
                                text = "Support the app's growth",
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
                        onClick = { uriHandler.openUri(config.privacyPolicyUri) },
                        shapes = ListItemDefaults.segmentedShapes(index = 0, count = 2),
                        colors =
                            ListItemDefaults.segmentedColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.PrivacyTip,
                                contentDescription = null,
                            )
                        },
                    ) {
                        Text("Privacy policy")
                    }
                    SegmentedListItem(
                        onClick = { uriHandler.openUri(config.sourceCodeUri) },
                        shapes = ListItemDefaults.segmentedShapes(index = 1, count = 2),
                        colors =
                            ListItemDefaults.segmentedColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        leadingContent = {
                            Icon(
                                imageVector = Icons.Outlined.Code,
                                contentDescription = null,
                            )
                        },
                    ) {
                        Text("Source code")
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun SettingsAppPreview() {
    FindMyIpTheme {
        CompositionLocalProvider(LocalFindMyIpConfig provides FindMyIpConfig()) {
            SettingsApp(onBack = {})
        }
    }
}
