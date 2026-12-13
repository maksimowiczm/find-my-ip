package com.maksimowiczm.findmyip.capabilities.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.maksimowiczm.core.compose.icons.Icons
import com.maksimowiczm.core.compose.icons.outlined.ArrowBack
import com.maksimowiczm.findmyip.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun LoadingScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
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
            )
        },
    ) {
        LoadingScreenContent(Modifier.fillMaxSize().padding(it).consumeWindowInsets(it))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingScreenContent(modifier: Modifier = Modifier) {
    Box(modifier) {
        LoadingIndicator(Modifier.size(160.dp).align(Alignment.Center))
    }
}

@Preview
@Composable
fun LoadingScreenPreview() {
    LoadingScreen(onBack = {})
}
