package com.maksimowiczm.findmyip.features.onboarding

import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.PrivacyTip
import com.maksimowiczm.findmyip.capabilities.brand.AppNameText
import com.maksimowiczm.findmyip.capabilities.config.LocalFindMyIpConfig
import com.maksimowiczm.findmyip.capabilities.theme.FindMyIpTheme
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalAnimationApi::class)
@Composable
internal fun LandingScreen(
    onContinue: () -> Unit,
    progress: (() -> Float)?,
    modifier: Modifier = Modifier,
) {
    val config = LocalFindMyIpConfig.current
    val uriHandler = LocalUriHandler.current
    val fabHeight = ButtonDefaults.LargeContainerHeight

    Scaffold(
        modifier = modifier,
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            updateTransition(progress).Crossfade(
                contentKey = { it != null },
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(fabHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    if (it == null)
                        Button(
                            onClick = onContinue,
                            shapes = ButtonDefaults.shapesFor(fabHeight),
                            contentPadding = ButtonDefaults.contentPaddingFor(fabHeight),
                        ) {
                            Text(
                                text = stringResource(Res.string.action_agree_and_continue),
                                style = ButtonDefaults.textStyleFor(fabHeight),
                            )
                        }
                    else
                        LinearWavyProgressIndicator(
                            progress = it,
                            modifier = Modifier.fillMaxWidth(),
                        )
                }
            }
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(contentPadding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AppNameText()

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    AssistChip(
                        onClick = { uriHandler.openUri(config.privacyPolicyUri) },
                        label = { Text(stringResource(Res.string.headline_privacy_policy)) },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.PrivacyTip,
                                contentDescription = null,
                                modifier = Modifier.size(AssistChipDefaults.IconSize),
                            )
                        },
                        border = AssistChipDefaults.assistChipBorder(enabled = true),
                    )

                    Text(
                        text = stringResource(Res.string.message_privacy_description),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun LandingScreenPreview() {
    FindMyIpTheme {
        LandingScreen(
            onContinue = {},
            progress = null,
        )
    }
}

@Preview
@Composable
private fun LandingScreenProgressPreview() {
    FindMyIpTheme {
        LandingScreen(
            onContinue = {},
            progress = { .67f },
        )
    }
}
